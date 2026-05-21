package com.gg.busstation.data.model

data class ReminderData(
    val reminderType: Int = TYPE_BOARDING,
    val routeName: String?,
    val stopName: String?,
    val co: String?,
    val routeId: Int,
    val bound: Int,
    val stopSeq: Int,
    val reminderMinutes: Int,
    val etaTime: String?,
    val isActive: Boolean = true
) {
    companion object {
        const val TYPE_BOARDING = 0
    }

    val id: Int = "${routeId}_${bound}_${stopSeq}_${reminderType}".hashCode()

    fun getNotificationTitle(): String = "上车提醒 - $routeName"
    fun getNotificationText(): String = "巴士即将到达 $stopName，请准备上车"
}
