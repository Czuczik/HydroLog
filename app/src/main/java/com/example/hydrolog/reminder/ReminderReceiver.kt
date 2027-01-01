package com.example.hydrolog.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.PowerManager
import android.widget.RemoteViews
import com.example.hydrolog.R
import com.example.hydrolog.data.AppDatabase
import com.example.hydrolog.data.DailyLogEntity
import com.example.hydrolog.data.ReminderSettings
import com.example.hydrolog.data.SettingsRepository
import com.example.hydrolog.widget.HydroLogVerticalWidgetProvider
import com.example.hydrolog.widget.HydroLogWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "com.example.hydrolog.ACTION_WATER_REMINDER" -> {
                val settingsRepo = SettingsRepository(context)
                val settings = settingsRepo.reminderSettings.value

                if (settings.enabled) {
                    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                    val isScreenOn = powerManager?.isInteractive ?: true
                    val shouldNotify = if (!settings.notifyWhenScreenOff) isScreenOn else true

                    if (shouldNotify) {
                        val cal = Calendar.getInstance()
                        val currentHourMin = String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
                        if (currentHourMin >= settings.startTime && currentHourMin <= settings.endTime) {
                            NotificationHelper.showWaterNotification(context, settings.soundEnabled, settings.soundType)
                        }
                    }

                    // Schedule next exact alarm for continuous background execution
                    ReminderManager.scheduleNextExactAlarm(context, settings)
                }
            }
            "com.example.hydrolog.ACTION_ADD_WATER",
            "com.example.hydrolog.ACTION_ADD_WATER_250" -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val dao = db.dailyLogDao()
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val todayKey = sdf.format(Date())

                        val log = dao.getLogByDate(todayKey) ?: DailyLogEntity(dateKey = todayKey)
                        val newWater = log.water + 250
                        dao.insertOrUpdate(log.copy(water = newWater))

                        val prefs = context.getSharedPreferences("hydrolog_widget_cache", Context.MODE_PRIVATE)
                        prefs.edit().putInt("today_water", newWater).apply()

                        val reminderJson = context.getSharedPreferences("hydrolog_settings", Context.MODE_PRIVATE).getString("reminder_settings", null)
                        val dailyGoal = try {
                            val gson = com.google.gson.Gson()
                            val type = object : com.google.gson.reflect.TypeToken<ReminderSettings>() {}.type
                            val settings = gson.fromJson<ReminderSettings>(reminderJson, type)
                            settings?.dailyGoalMl ?: 2000
                        } catch (_: Exception) {
                            2000
                        }
                        val pct = ((newWater.toFloat() / dailyGoal) * 100).toInt().coerceAtMost(100)

                        // 1. Flash click feedback (green color + checkmark)
                        val appWidgetManager = android.appwidget.AppWidgetManager.getInstance(context)

                        val cn2x1 = android.content.ComponentName(context, HydroLogWidgetProvider::class.java)
                        for (id in appWidgetManager.getAppWidgetIds(cn2x1)) {
                            val views = RemoteViews(context.packageName, R.layout.widget_drops_2x1)
                            views.setInt(R.id.btn_add_250, "setBackgroundColor", Color.parseColor("#22C55E"))
                            views.setTextViewText(R.id.text_btn_250, "✓ +250")
                            views.setTextViewText(R.id.widget_text_pct, "$pct%")
                            views.setTextViewText(R.id.widget_text_ml, "$newWater / $dailyGoal ml")
                            appWidgetManager.updateAppWidget(id, views)
                        }

                        val cn1x2 = android.content.ComponentName(context, HydroLogVerticalWidgetProvider::class.java)
                        for (id in appWidgetManager.getAppWidgetIds(cn1x2)) {
                            val views = RemoteViews(context.packageName, R.layout.widget_drops_1x2)
                            views.setInt(R.id.btn_add_250_v, "setBackgroundColor", Color.parseColor("#22C55E"))
                            views.setTextViewText(R.id.text_btn_250_v, "✓ +250")
                            views.setTextViewText(R.id.widget_text_pct_v, "$pct%")
                            views.setTextViewText(R.id.widget_text_ml_v, "$newWater/$dailyGoal")
                            appWidgetManager.updateAppWidget(id, views)
                        }

                        // 2. Wait 500ms
                        delay(500)

                        // 3. Reset background resource and normal text explicitly
                        for (id in appWidgetManager.getAppWidgetIds(cn2x1)) {
                            val views = RemoteViews(context.packageName, R.layout.widget_drops_2x1)
                            views.setInt(R.id.btn_add_250, "setBackgroundResource", R.drawable.widget_button_bg)
                            views.setTextViewText(R.id.text_btn_250, "💧 +250")
                            views.setTextViewText(R.id.widget_text_pct, "$pct%")
                            views.setTextViewText(R.id.widget_text_ml, "$newWater / $dailyGoal ml")
                            appWidgetManager.updateAppWidget(id, views)
                        }
                        for (id in appWidgetManager.getAppWidgetIds(cn1x2)) {
                            val views = RemoteViews(context.packageName, R.layout.widget_drops_1x2)
                            views.setInt(R.id.btn_add_250_v, "setBackgroundResource", R.drawable.widget_button_bg)
                            views.setTextViewText(R.id.text_btn_250_v, "💧 +250")
                            views.setTextViewText(R.id.widget_text_pct_v, "$pct%")
                            views.setTextViewText(R.id.widget_text_ml_v, "$newWater/$dailyGoal")
                            appWidgetManager.updateAppWidget(id, views)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            "com.example.hydrolog.ACTION_ADD_WATER_500" -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val dao = db.dailyLogDao()
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val todayKey = sdf.format(Date())

                        val log = dao.getLogByDate(todayKey) ?: DailyLogEntity(dateKey = todayKey)
                        val newWater = log.water + 500
                        dao.insertOrUpdate(log.copy(water = newWater))

                        val prefs = context.getSharedPreferences("hydrolog_widget_cache", Context.MODE_PRIVATE)
                        prefs.edit().putInt("today_water", newWater).apply()

                        HydroLogWidgetProvider.updateAll(context)
                        HydroLogVerticalWidgetProvider.updateAll(context)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
