package com.example.hydrolog.data

data class ReminderSettings(
    val enabled: Boolean = false,
    val intervalMinutes: Int = 60,
    val startTime: String = "08:00",
    val endTime: String = "21:00",
    val soundEnabled: Boolean = true,
    val soundType: String = "water",
    val notifyWhenScreenOff: Boolean = true,
    val dailyGoalMl: Int = 2000,
    val calculationMode: String = "manual", // "manual" or "dynamic"
    val servingSizeMl: Int = 250
)
