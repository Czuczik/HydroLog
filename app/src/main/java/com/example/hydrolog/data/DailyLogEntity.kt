package com.example.hydrolog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val dateKey: String, // format "YYYY-MM-DD"
    val water: Int = 0,
    val vitD: Boolean = false,
    val magnez: Boolean = false
)
