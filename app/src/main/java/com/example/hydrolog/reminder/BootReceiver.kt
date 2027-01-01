package com.example.hydrolog.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.hydrolog.data.SettingsRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val settingsRepo = SettingsRepository(context)
            val settings = settingsRepo.reminderSettings.value
            if (settings.enabled) {
                ReminderManager.scheduleReminders(context, settings)
            }
        }
    }
}
