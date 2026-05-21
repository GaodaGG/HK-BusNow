package com.gg.busstation.platform

import com.gg.busstation.data.model.Location

/**
 * Desktop 端定位提供者为 no-op
 */
actual class PlatformLocationProvider {
    actual fun getLocation(): Location? = null
    actual fun distance(a: Location, b: Location): Double {
        val latDiff = a.latitude - b.latitude
        val lonDiff = a.longitude - b.longitude
        return kotlin.math.sqrt(latDiff * latDiff + lonDiff * lonDiff) * 111_000.0
    }
}
