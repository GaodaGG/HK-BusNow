package com.gg.busstation.platform

import com.gg.busstation.data.model.ReminderData

/**
 * 提醒注册表，供 PlatformReminderScheduler 与 ReminderReceiver 共享状态。
 * 在 Koin 注入完善前使用 object 单例。
 */
object ReminderRegistry {
    private val activeReminders = mutableMapOf<Int, ReminderData>()

    fun register(data: ReminderData) {
        activeReminders[data.id] = data
    }

    fun unregister(id: Int) {
        activeReminders.remove(id)
    }

    fun clear() {
        activeReminders.clear()
    }

    fun get(id: Int): ReminderData? = activeReminders[id]

    fun hasActive(routeId: Int, bound: Int, stopSeq: Int, reminderType: Int): Boolean {
        return activeReminders.values.any {
            it.routeId == routeId && it.bound == bound &&
                it.stopSeq == stopSeq && it.reminderType == reminderType
        }
    }
}
