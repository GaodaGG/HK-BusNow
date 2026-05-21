package com.gg.busstation.platform

/**
 * 平台通知管理器 expect 定义
 */
expect class PlatformNotificationManager {
    fun showNotification(id: Int, title: String, text: String)
}
