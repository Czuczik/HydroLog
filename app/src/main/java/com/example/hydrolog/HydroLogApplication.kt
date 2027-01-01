package com.example.hydrolog

import android.app.Application
import com.example.hydrolog.reminder.NotificationHelper

class HydroLogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
