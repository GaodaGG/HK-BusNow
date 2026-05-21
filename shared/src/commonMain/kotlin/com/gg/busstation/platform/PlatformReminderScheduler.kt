package com.gg.busstation.platform

import com.gg.busstation.data.model.ReminderData

/**
 * 平台提醒调度器 expect 定义
 */
expect class PlatformReminderScheduler {
    fun schedule(reminderData: ReminderData, triggerTime: Long): Boolean
    fun cancel(id: Int)
    fun hasActiveReminder(routeId: Int, bound: Int, stopSeq: Int, reminderType: Int): Boolean
}
