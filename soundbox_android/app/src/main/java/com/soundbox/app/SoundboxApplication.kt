package com.soundbox.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.soundbox.app.controller.SmsReceiverController
import com.soundbox.app.service.SoundboxForegroundService

class SoundboxApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        SmsReceiverController.syncWithPreferences(this)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val channel = NotificationChannel(
            SoundboxForegroundService.NOTIFICATION_CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notification_channel_description)
        }

        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
