package com.gg.busstation.platform

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import com.gg.busstation.data.model.Location

actual class PlatformLocationProvider(private val context: Context) {
    @SuppressLint("MissingPermission")
    actual fun getLocation(): Location? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val lastKnown = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        return lastKnown?.let { Location(it.latitude, it.longitude) }
    }

    actual fun distance(a: Location, b: Location): Double {
        val result = FloatArray(1)
        android.location.Location.distanceBetween(
            a.latitude, a.longitude,
            b.latitude, b.longitude,
            result
        )
        return result[0].toDouble()
    }
}
