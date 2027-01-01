package com.example.hydrolog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hydrolog.data.AppDatabase
import com.example.hydrolog.data.DailyLogEntity
import com.example.hydrolog.data.HydroLogRepository
import com.example.hydrolog.data.ReminderSettings
import com.example.hydrolog.data.SettingsRepository
import com.example.hydrolog.reminder.ReminderManager
import com.example.hydrolog.widget.HydroLogWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HydroLogRepository

    val themeMode: StateFlow<String>
    val reminderSettings: StateFlow<ReminderSettings>

    private val _todayLog = MutableStateFlow(DailyLogEntity(dateKey = getTodayDateKey()))
    val todayLog: StateFlow<DailyLogEntity> = _todayLog.asStateFlow()

    private val _historyLogs = MutableStateFlow<List<DailyLogEntity>>(emptyList())
    val historyLogs: StateFlow<List<DailyLogEntity>> = _historyLogs.asStateFlow()

    private val _lastActions = MutableStateFlow<List<ActionRecord>>(emptyList())
    val lastActions: StateFlow<List<ActionRecord>> = _lastActions.asStateFlow()

    private val _chartRange = MutableStateFlow(7)
    val chartRange: StateFlow<Int> = _chartRange.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        val settingsRepo = SettingsRepository(application)
        repository = HydroLogRepository(database.dailyLogDao(), settingsRepo)

        themeMode = settingsRepo.themeMode
        reminderSettings = settingsRepo.reminderSettings

        viewModelScope.launch {
            repository.allLogsFlow.collect { logs ->
                _historyLogs.value = logs
                val todayKey = getTodayDateKey()
                val currentToday = logs.find { it.dateKey == todayKey } ?: DailyLogEntity(dateKey = todayKey)
                _todayLog.value = currentToday
                updateWidgetCacheAndRefresh(currentToday.water)
            }
        }
    }

    private fun updateWidgetCacheAndRefresh(water: Int) {
        val app = getApplication<Application>()
        val prefs = app.getSharedPreferences("hydrolog_widget_cache", android.content.Context.MODE_PRIVATE)
        prefs.edit().putInt("today_water", water).apply()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                HydroLogWidgetProvider.updateAll(app)
                com.example.hydrolog.widget.HydroLogVerticalWidgetProvider.updateAll(app)
            } catch (_: Exception) {}
        }
    }

    fun getTodayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getFormattedDateString(): String {
        val now = Date()
        val sdf = SimpleDateFormat("EEEE, d MMMM", Locale("pl", "PL"))
        val str = sdf.format(now)
        return str.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("pl", "PL")) else it.toString() }
    }

    fun addWater(amount: Int) {
        viewModelScope.launch {
            val key = getTodayDateKey()
            val current = repository.getLogByDate(key)
            val newWater = (current.water + amount).coerceAtLeast(0)
            val delta = newWater - current.water
            if (delta != 0) {
                _lastActions.value = _lastActions.value + ActionRecord("water", key, delta)
            }
            val updated = current.copy(water = newWater)
            repository.updateLog(updated)
            _todayLog.value = updated
            updateWidgetCacheAndRefresh(updated.water)
        }
    }

    fun toggleVitD() {
        viewModelScope.launch {
            val key = getTodayDateKey()
            val current = repository.getLogByDate(key)
            val newVitD = !current.vitD
            _lastActions.value = _lastActions.value + ActionRecord("vitD", key)
            val updated = current.copy(vitD = newVitD)
            repository.updateLog(updated)
            _todayLog.value = updated
        }
    }

    fun toggleMagnez() {
        viewModelScope.launch {
            val key = getTodayDateKey()
            val current = repository.getLogByDate(key)
            val newMg = !current.magnez
            _lastActions.value = _lastActions.value + ActionRecord("magnez", key)
            val updated = current.copy(magnez = newMg)
            repository.updateLog(updated)
            _todayLog.value = updated
        }
    }

    fun undoLastAction() {
        viewModelScope.launch {
            val list = _lastActions.value.toMutableList()
            if (list.isEmpty()) return@launch
            val last = list.removeAt(list.size - 1)
            _lastActions.value = list

            val current = repository.getLogByDate(last.dateKey)
            val updated = when (last.type) {
                "water" -> current.copy(water = (current.water - last.delta).coerceAtLeast(0))
                "vitD" -> current.copy(vitD = !current.vitD)
                "magnez" -> current.copy(magnez = !current.magnez)
                else -> current
            }
            repository.updateLog(updated)
            if (last.dateKey == getTodayDateKey()) {
                _todayLog.value = updated
                updateWidgetCacheAndRefresh(updated.water)
            }
        }
    }

    fun toggleTheme() {
        val next = if (themeMode.value == "dark") "light" else "dark"
        repository.settingsRepository.setThemeMode(next)
    }

    fun saveReminders(settings: ReminderSettings) {
        repository.settingsRepository.saveReminderSettings(settings)
        ReminderManager.scheduleReminders(getApplication(), settings)
    }

    fun setChartRange(range: Int) {
        _chartRange.value = range
    }

    suspend fun exportDataJson(): String {
        return repository.exportJson()
    }

    fun importDataJson(json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.importJson(json)
            if (success) {
                val current = repository.getLogByDate(getTodayDateKey())
                _todayLog.value = current
                updateWidgetCacheAndRefresh(current.water)
            }
            onResult(success)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _lastActions.value = emptyList()
            val todayKey = getTodayDateKey()
            _todayLog.value = DailyLogEntity(dateKey = todayKey)
            updateWidgetCacheAndRefresh(0)
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
