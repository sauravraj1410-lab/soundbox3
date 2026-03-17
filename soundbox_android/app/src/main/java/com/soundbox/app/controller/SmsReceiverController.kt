package com.soundbox.app.controller

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.soundbox.app.data.SettingsRepository
import com.soundbox.app.receiver.SmsReceiver

object SmsReceiverController {
    fun setEnabled(context: Context, enabled: Boolean) {
        val component = ComponentName(context, SmsReceiver::class.java)
        val newState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

        context.packageManager.setComponentEnabledSetting(
            component,
            newState,
            PackageManager.DONT_KILL_APP,
        )
    }

    fun syncWithPreferences(context: Context) {
        setEnabled(context, SettingsRepository(context).isSoundboxEnabled())
    }
}
