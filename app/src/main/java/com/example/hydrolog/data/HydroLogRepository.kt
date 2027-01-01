package com.example.hydrolog.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow

class HydroLogRepository(
    private val dao: DailyLogDao,
    val settingsRepository: SettingsRepository
) {
    private val gson = Gson()

    val allLogsFlow: Flow<List<DailyLogEntity>> = dao.getAllLogsFlow()

    fun getLogByDateFlow(dateKey: String): Flow<DailyLogEntity?> = dao.getLogByDateFlow(dateKey)

    suspend fun getLogByDate(dateKey: String): DailyLogEntity {
        return dao.getLogByDate(dateKey) ?: DailyLogEntity(dateKey = dateKey)
    }

    suspend fun updateLog(log: DailyLogEntity) {
        dao.insertOrUpdate(log)
    }

    suspend fun clearHistory() {
        dao.deleteAll()
    }

    suspend fun exportJson(): String {
        val logs = dao.getAllLogs()
        val map = mutableMapOf<String, Map<String, Any>>()
        for (log in logs) {
            map[log.dateKey] = mapOf(
                "water" to log.water,
                "vitD" to log.vitD,
                "magnez" to log.magnez
            )
        }
        return gson.toJson(map)
    }

    suspend fun importJson(jsonContent: String): Boolean {
        return try {
            val type = object : TypeToken<Map<String, Map<String, Any>>>() {}.type
            val map: Map<String, Map<String, Any>> = gson.fromJson(jsonContent, type)
            val entities = mutableListOf<DailyLogEntity>()
            for ((key, value) in map) {
                val water = (value["water"] as? Number)?.toInt() ?: 0
                val vitD = (value["vitD"] as? Boolean) ?: false
                val magnez = (value["magnez"] as? Boolean) ?: false
                entities.add(DailyLogEntity(dateKey = key, water = water, vitD = vitD, magnez = magnez))
            }
            if (entities.isNotEmpty()) {
                dao.insertAll(entities)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
