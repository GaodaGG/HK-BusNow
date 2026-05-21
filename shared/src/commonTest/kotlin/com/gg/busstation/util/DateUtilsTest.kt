package com.gg.busstation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DateUtilsTest {

    @Test
    fun parseEtaMinutes_null_returnsNegativeOne() {
        assertEquals(-1, parseEtaMinutes(null))
    }

    @Test
    fun parseEtaMinutes_invalidFormat_returnsNegativeOne() {
        assertEquals(-1, parseEtaMinutes("not-a-date"))
        assertEquals(-1, parseEtaMinutes("2025-01-01"))
    }

    @Test
    fun parseEtaMinutes_futureEta_returnsPositiveMinutes() {
        val future = Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(7))
        val etaString = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(future)
        val result = parseEtaMinutes(etaString)
        assertTrue(result in 6..8, "Expected ~7 but got $result")
    }

    @Test
    fun parseEtaMinutes_pastEta_returnsNegativeMinutes() {
        val past = Date(System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(3))
        val etaString = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(past)
        val result = parseEtaMinutes(etaString)
        assertTrue(result in -5..-2, "Expected ~-3 but got $result")
    }

    @Test
    fun parseEtaMinutes_roundsUpWhen30SecondsOrMore() {
        val base = System.currentTimeMillis()
        val target = Date(base + TimeUnit.MINUTES.toMillis(5) + 35_000)
        val etaString = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(target)
        val result = parseEtaMinutes(etaString)
        assertEquals(6, result)
    }

    @Test
    fun parseEtaMinutes_roundsDownWhenLessThan30Seconds() {
        val base = System.currentTimeMillis()
        val target = Date(base + TimeUnit.MINUTES.toMillis(5) + 10_000)
        val etaString = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(target)
        val result = parseEtaMinutes(etaString)
        assertEquals(5, result)
    }
}
