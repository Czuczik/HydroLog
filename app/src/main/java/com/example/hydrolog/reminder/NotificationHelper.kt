package com.example.hydrolog.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.hydrolog.MainActivity
import com.example.hydrolog.R

object NotificationHelper {
    const val CHANNEL_ID_WATER = "hydrolog_reminders_water"
    const val CHANNEL_ID_SYSTEM = "hydrolog_reminders_system"
    const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context, soundType: String = "water") {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = if (soundType == "water") CHANNEL_ID_WATER else CHANNEL_ID_SYSTEM
            val name = if (soundType == "water") "Przypomnienia o wodzie (Dźwięk wody)" else "Przypomnienia o wodzie (Dźwięk systemowy)"
            val descriptionText = "Powiadomienia przypominające o regularnym piciu wody"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val soundUri = if (soundType == "water") {
                Uri.parse("android.resource://${context.packageName}/${R.raw.water_pouring}")
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
                enableVibration(true)
            }

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            channel.setSound(soundUri, audioAttributes)

            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showWaterNotification(context: Context, soundEnabled: Boolean = true, soundType: String = "water") {
        createNotificationChannel(context, soundType)
        val channelId = if (soundType == "water") CHANNEL_ID_WATER else CHANNEL_ID_SYSTEM

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Add +250ml action intent
        val addWaterIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.example.hydrolog.ACTION_ADD_WATER"
        }
        val addWaterPendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            addWaterIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("HydroLog")
            .setContentText("Czas napić się wody! 🥛")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(0, "+250 ml", addWaterPendingIntent)

        if (soundEnabled) {
            val soundUri = if (soundType == "water") {
                Uri.parse("android.resource://${context.packageName}/${R.raw.water_pouring}")
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }
            builder.setSound(soundUri)
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    fun playTestSound(context: Context, soundType: String) {
        try {
            if (soundType == "water") {
                val mp = MediaPlayer.create(context, R.raw.water_pouring)
                mp?.setOnCompletionListener { it.release() }
                mp?.start()
            } else {
                val ringtone = RingtoneManager.getRingtone(context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                ringtone?.play()
            }
        } catch (_: Exception) {}
    }
}
