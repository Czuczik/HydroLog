package com.example.hydrolog.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.hydrolog.MainActivity
import com.example.hydrolog.R

class HydroLogWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("hydrolog_widget_cache", Context.MODE_PRIVATE)
            val water = prefs.getInt("today_water", 0)

            val reminderJson = context.getSharedPreferences("hydrolog_settings", Context.MODE_PRIVATE).getString("reminder_settings", null)
            val dailyGoal = try {
                val gson = com.google.gson.Gson()
                val type = object : com.google.gson.reflect.TypeToken<com.example.hydrolog.data.ReminderSettings>() {}.type
                val settings = gson.fromJson<com.example.hydrolog.data.ReminderSettings>(reminderJson, type)
                settings?.dailyGoalMl ?: 2000
            } catch (_: Exception) {
                2000
            }

            val pct = ((water.toFloat() / dailyGoal) * 100).toInt().coerceAtMost(100)

            val views = RemoteViews(context.packageName, R.layout.widget_drops_2x1)
            views.setTextViewText(R.id.widget_text_pct, "$pct%")
            views.setTextViewText(R.id.widget_text_ml, "$water / $dailyGoal ml")

            // Intent for +250ml
            val intent250 = Intent(context, com.example.hydrolog.reminder.ReminderReceiver::class.java).apply {
                action = "com.example.hydrolog.ACTION_ADD_WATER_250"
            }
            val pending250 = PendingIntent.getBroadcast(
                context,
                250,
                intent250,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btn_add_250, pending250)

            // Percentage box and root click opens app
            val appIntent = Intent(context, MainActivity::class.java)
            val pendingApp = PendingIntent.getActivity(
                context,
                0,
                appIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_percentage_box, pendingApp)
            views.setOnClickPendingIntent(R.id.widget_root, pendingApp)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateAll(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, HydroLogWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}
