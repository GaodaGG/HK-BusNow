package com.gg.busstation.platform

import com.gg.busstation.data.model.Location

/**
 * 平台定位提供者 expect 定义
 */
expect class PlatformLocationProvider {
    fun getLocation(): Location?
    fun distance(a: Location, b: Location): Double
}
