package com.gg.busstation.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.gg.busstation.data.model.ReminderData

actual class PlatformReminderScheduler(private val context: Context) {

    actual fun schedule(reminderData: ReminderData, triggerTime: Long): Boolean {
        if (triggerTime <= System.currentTimeMillis()) {
            return false
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMINDER
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderData.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderData.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }

        ReminderRegistry.register(reminderData)
        return true
    }

    actual fun cancel(id: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
        ReminderRegistry.unregister(id)
    }

    actual fun hasActiveReminder(
        routeId: Int,
        bound: Int,
        stopSeq: Int,
        reminderType: Int
    ): Boolean {
        return ReminderRegistry.hasActive(routeId, bound, stopSeq, reminderType)
    }
}
