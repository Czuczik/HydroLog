package com.example.hydrolog.reminder

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.hydrolog.data.ReminderSettings
import com.example.hydrolog.data.SettingsRepository
import java.util.concurrent.TimeUnit

object ReminderManager {
    private const val WORK_NAME = "hydrolog_water_reminder_work"
    private const val ALARM_REQUEST_CODE = 2002

    fun scheduleReminders(context: Context, settings: ReminderSettings) {
        val workManager = WorkManager.getInstance(context)

        if (!settings.enabled) {
            workManager.cancelUniqueWork(WORK_NAME)
            cancelExactAlarm(context)
            return
        }

        // 1. WorkManager Periodic Task (Runs in background even when app is killed)
        val repeatInterval = if (settings.intervalMinutes < 15) 15L else settings.intervalMinutes.toLong()
        val reminderWorkRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            repeatInterval, TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            reminderWorkRequest
        )

        // 2. AlarmManager Exact Task (Guarantees exact minute timing in sleep mode)
        scheduleNextExactAlarm(context, settings)
    }

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleNextExactAlarm(context: Context, settings: ReminderSettings? = null) {
        val activeSettings = settings ?: SettingsRepository(context).reminderSettings.value
        if (!activeSettings.enabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.example.hydrolog.ACTION_WATER_REMINDER"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = System.currentTimeMillis() + (activeSettings.intervalMinutes * 60 * 1000L)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: Exception) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelExactAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.example.hydrolog.ACTION_WATER_REMINDER"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
