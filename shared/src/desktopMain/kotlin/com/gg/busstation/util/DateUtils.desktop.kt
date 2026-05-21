package com.gg.busstation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun parseEtaMinutes(etaString: String?): Long {
    if (etaString == null) return -1
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
        val date = sdf.parse(etaString)!!
        val now = Date()
        val diff = date.time - now.time
        val minutes = diff / 60000
        if (diff % 60000 >= 30000) minutes + 1 else minutes
    } catch (e: Exception) {
        -1
    }
}
