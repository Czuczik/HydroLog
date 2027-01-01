package com.example.hydrolog.reminder

import android.content.Context
import android.os.PowerManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.hydrolog.data.SettingsRepository
import java.util.Calendar

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val settingsRepo = SettingsRepository(applicationContext)
        val settings = settingsRepo.reminderSettings.value

        if (settings.enabled) {
            val powerManager = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val isScreenOn = powerManager?.isInteractive ?: true
            val shouldNotify = if (!settings.notifyWhenScreenOff) isScreenOn else true

            if (shouldNotify) {
                val cal = Calendar.getInstance()
                val currentHourMin = String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
                if (currentHourMin >= settings.startTime && currentHourMin <= settings.endTime) {
                    NotificationHelper.showWaterNotification(applicationContext, settings.soundEnabled, settings.soundType)
                }
            }
        }
        return Result.success()
    }
}
