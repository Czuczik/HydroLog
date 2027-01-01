package com.example.hydrolog.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hydrolog_settings", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _themeMode = MutableStateFlow(getThemeModeInternal())
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _reminderSettings = MutableStateFlow(getReminderSettingsInternal())
    val reminderSettings: StateFlow<ReminderSettings> = _reminderSettings.asStateFlow()

    private fun getThemeModeInternal(): String {
        return prefs.getString("theme_mode", "light") ?: "light"
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString("theme_mode", mode).apply()
        _themeMode.value = mode
    }

    private fun getReminderSettingsInternal(): ReminderSettings {
        val json = prefs.getString("reminder_settings", null)
        return if (json != null) {
            try {
                gson.fromJson(json, ReminderSettings::class.java)
            } catch (e: Exception) {
                ReminderSettings()
            }
        } else {
            ReminderSettings()
        }
    }

    fun saveReminderSettings(settings: ReminderSettings) {
        val json = gson.toJson(settings)
        prefs.edit().putString("reminder_settings", json).apply()
        _reminderSettings.value = settings
    }
}
