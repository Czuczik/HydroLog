package com.example.hydrolog.ui

data class ActionRecord(
    val type: String, // "water", "vitD", "magnez"
    val dateKey: String,
    val delta: Int = 0
)
