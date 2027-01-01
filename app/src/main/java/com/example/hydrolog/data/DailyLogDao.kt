package com.example.hydrolog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs")
    fun getAllLogsFlow(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs")
    suspend fun getAllLogs(): List<DailyLogEntity>

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey")
    suspend fun getLogByDate(dateKey: String): DailyLogEntity?

    @Query("SELECT * FROM daily_logs WHERE dateKey = :dateKey")
    fun getLogByDateFlow(dateKey: String): Flow<DailyLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DailyLogEntity>)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAll()
}
