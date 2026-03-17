package com.soundbox.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import androidx.core.content.ContextCompat
import com.soundbox.app.data.SettingsRepository
import com.soundbox.app.parser.PaymentParser
import com.soundbox.app.service.SoundboxForegroundService

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION != intent.action) {
            return
        }

        val settingsRepository = SettingsRepository(context)
        if (!settingsRepository.isSoundboxEnabled()) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) {
            return
        }

        val sender = messages.firstOrNull()?.originatingAddress
        val body = messages.joinToString(separator = "") { it.messageBody.orEmpty() }.trim()

        if (PaymentParser.parse(sender, body) == null) {
            return
        }

        try {
            val serviceIntent = SoundboxForegroundService.createIntent(context, sender, body)
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (exception: Exception) {
            Log.e(TAG, "Unable to start soundbox foreground service", exception)
        }
    }

    companion object {
        private const val TAG = "SmsReceiver"
    }
}
