package com.gg.busstation.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMINDER) return

        val id = intent.getIntExtra(EXTRA_REMINDER_ID, -1)
        if (id == -1) return

        val reminderData = ReminderRegistry.get(id) ?: return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannel(manager)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        val notification = builder
            .setContentTitle(reminderData.getNotificationTitle())
            .setContentText(reminderData.getNotificationText())
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)
            .build()

        manager.notify(id, notification)
        ReminderRegistry.unregister(id)
    }

    private fun createChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.enableVibration(true)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_REMINDER = "com.gg.busstation.ACTION_REMINDER"
        const val EXTRA_REMINDER_ID = "reminder_id"
        private const val CHANNEL_ID = "bus_station_boarding"
        private const val CHANNEL_NAME = "Boarding Reminder"
    }
}
