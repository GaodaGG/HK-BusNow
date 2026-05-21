package com.gg.busstation.platform

/**
 * Desktop 端通知管理器为 no-op
 */
actual class PlatformNotificationManager {
    actual fun showNotification(id: Int, title: String, text: String) {
        // Desktop 端暂不实现通知
    }
}
