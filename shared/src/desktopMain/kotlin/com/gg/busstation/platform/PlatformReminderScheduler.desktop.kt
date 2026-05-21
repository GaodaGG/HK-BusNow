package com.gg.busstation.platform

import com.gg.busstation.data.model.ReminderData

/**
 * Desktop 端提醒调度器为 no-op
 */
actual class PlatformReminderScheduler {
    actual fun schedule(reminderData: ReminderData, triggerTime: Long): Boolean = false
    actual fun cancel(id: Int) {}
    actual fun hasActiveReminder(routeId: Int, bound: Int, stopSeq: Int, reminderType: Int): Boolean = false
}
