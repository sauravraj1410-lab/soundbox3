package com.soundbox.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.app.NotificationCompat
import com.soundbox.app.R
import com.soundbox.app.data.LocalHistoryDatabase
import com.soundbox.app.data.PaymentTransactionEntity
import com.soundbox.app.data.SettingsRepository
import com.soundbox.app.network.ApiClient
import com.soundbox.app.network.PaymentRequest
import com.soundbox.app.network.PaymentResponse
import com.soundbox.app.parser.ParsedPayment
import com.soundbox.app.parser.PaymentParser
import com.soundbox.app.ui.MainActivity
import com.soundbox.app.util.CurrencyFormatter
import java.util.Locale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class SoundboxForegroundService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processingMutex = Mutex()
    private val ttsReady = CompletableDeferred<Boolean>()

    private lateinit var settingsRepository: SettingsRepository
    private var wakeLock: PowerManager.WakeLock? = null
    private var textToSpeech: TextToSpeech? = null
    private var pendingRuns = 0

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        acquireWakeLock()
        initializeTextToSpeech()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            NOTIFICATION_ID,
            buildNotification(getString(R.string.notification_processing)),
        )

        if (!settingsRepository.isSoundboxEnabled()) {
            stopCurrentRun(startId)
            return START_NOT_STICKY
        }

        val message = intent?.getStringExtra(EXTRA_MESSAGE).orEmpty()
        val sender = intent?.getStringExtra(EXTRA_SENDER)

        if (intent?.action != ACTION_PROCESS_SMS || message.isBlank()) {
            stopCurrentRun(startId)
            return START_NOT_STICKY
        }

        synchronized(this) {
            pendingRuns += 1
        }

        serviceScope.launch {
            processPaymentSms(sender, message, startId)
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        if (!ttsReady.isCompleted) {
            ttsReady.complete(false)
        }
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        if (wakeLock?.isHeld == true) {
            wakeLock?.release()
        }
        super.onDestroy()
    }

    private suspend fun processPaymentSms(sender: String?, message: String, startId: Int) {
        processingMutex.withLock {
            try {
                val parsedPayment = PaymentParser.parse(sender, message) ?: return@withLock

                val response = syncWithBackend(parsedPayment)
                val speechText = resolveSpeechText(parsedPayment.amount, response)
                val backendStatus = when {
                    response != null -> getString(R.string.transaction_status_synced)
                    settingsRepository.hasServerConfiguration() -> getString(R.string.transaction_status_queued)
                    else -> getString(R.string.transaction_status_local_only)
                }

                LocalHistoryDatabase.getInstance(this).paymentTransactionDao().insert(
                    PaymentTransactionEntity(
                        amount = parsedPayment.amount,
                        sender = parsedPayment.sender,
                        rawMessage = parsedPayment.messageText,
                        announcement = speechText,
                        backendStatus = backendStatus,
                        createdAt = System.currentTimeMillis(),
                    ),
                )

                speakAnnouncement(speechText)
            } finally {
                completeRun(startId)
            }
        }
    }

    private suspend fun syncWithBackend(parsedPayment: ParsedPayment): PaymentResponse? {
        if (!settingsRepository.hasServerConfiguration()) {
            return null
        }

        return try {
            val response = ApiClient.create(settingsRepository.getBackendUrl()).submitPayment(
                apiKey = settingsRepository.getApiKey(),
                request = PaymentRequest(
                    amount = parsedPayment.amount,
                    senderName = parsedPayment.sender,
                    messageText = parsedPayment.messageText,
                ),
            )
            if (response.isSuccessful) {
                response.body()
            } else {
                Log.w(TAG, "Backend returned ${response.code()} for payment sync")
                null
            }
        } catch (exception: Exception) {
            Log.e(TAG, "Payment sync failed", exception)
            null
        }
    }

    private fun resolveSpeechText(amount: String, backendResponse: PaymentResponse?): String {
        return when (settingsRepository.getLanguage()) {
            SettingsRepository.LANGUAGE_HINDI ->
                "${CurrencyFormatter.plainAmount(amount)} रुपये प्राप्त हुए"
            else -> backendResponse?.announcement ?: "${CurrencyFormatter.format(amount)} received"
        }
    }

    private suspend fun speakAnnouncement(text: String) {
        if (text.isBlank()) {
            return
        }

        val ready = withTimeoutOrNull(5_000L) { ttsReady.await() } ?: false
        if (!ready) {
            return
        }

        val audioManager = getSystemService(AudioManager::class.java)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener { }
            .build()
        val originalVolume = if (settingsRepository.isLoudModeEnabled()) {
            audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        } else {
            null
        }

        try {
            audioManager.requestAudioFocus(audioFocusRequest)
            if (settingsRepository.isLoudModeEnabled()) {
                audioManager.setStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
                    0,
                )
            }

            val tts = textToSpeech ?: return
            val completion = CompletableDeferred<Unit>()

            withContext(Dispatchers.Main) {
                val preferredLocale = if (settingsRepository.getLanguage() == SettingsRepository.LANGUAGE_HINDI) {
                    Locale("hi", "IN")
                } else {
                    Locale.US
                }

                val languageResult = tts.setLanguage(preferredLocale)
                if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                    languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    tts.language = Locale.US
                }

                tts.setAudioAttributes(audioAttributes)
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        if (!completion.isCompleted) {
                            completion.complete(Unit)
                        }
                    }

                    override fun onError(utteranceId: String?) {
                        if (!completion.isCompleted) {
                            completion.complete(Unit)
                        }
                    }
                })

                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                }
                val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID)
                if (result == TextToSpeech.ERROR && !completion.isCompleted) {
                    completion.complete(Unit)
                }
            }

            withTimeoutOrNull(15_000L) { completion.await() }
        } finally {
            if (settingsRepository.isLoudModeEnabled() && originalVolume != null) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, originalVolume, 0)
            }
            audioManager.abandonAudioFocusRequest(audioFocusRequest)
        }
    }

    private fun initializeTextToSpeech() {
        Handler(Looper.getMainLooper()).post {
            textToSpeech = TextToSpeech(applicationContext) { status ->
                if (!ttsReady.isCompleted) {
                    ttsReady.complete(status == TextToSpeech.SUCCESS)
                }
            }
        }
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(PowerManager::class.java)
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "$packageName:paymentWakeLock",
        ).apply {
            setReferenceCounted(false)
            acquire(30_000L)
        }
    }

    private fun buildNotification(contentText: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_soundbox)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    private fun stopCurrentRun(startId: Int) {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
    }

    private fun completeRun(startId: Int) {
        val shouldStop = synchronized(this) {
            pendingRuns = (pendingRuns - 1).coerceAtLeast(0)
            pendingRuns == 0
        }

        if (shouldStop) {
            stopCurrentRun(startId)
        }
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "soundbox_payment_events"

        private const val TAG = "SoundboxService"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_PROCESS_SMS = "com.soundbox.app.action.PROCESS_SMS"
        private const val EXTRA_SENDER = "extra_sender"
        private const val EXTRA_MESSAGE = "extra_message"
        private const val UTTERANCE_ID = "payment_announcement"

        fun createIntent(context: Context, sender: String?, message: String): Intent {
            return Intent(context, SoundboxForegroundService::class.java).apply {
                action = ACTION_PROCESS_SMS
                putExtra(EXTRA_SENDER, sender)
                putExtra(EXTRA_MESSAGE, message)
            }
        }
    }
}
