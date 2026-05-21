package com.gg.busstation

import com.gg.busstation.data.model.Feature
import com.gg.busstation.data.model.Route
import java.util.Date
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BusDataManagerTest {

    @Test
    fun getMinutesRemaining_futureDate_returnsPositiveMinutes() {
        val future = Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(10))
        val result = BusDataManager.getMinutesRemaining(future)
        assertTrue(result in 9..10)
    }

    @Test
    fun getMinutesRemaining_pastDate_returnsNegativeMinutes() {
        val past = Date(System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5))
        val result = BusDataManager.getMinutesRemaining(past)
        assertTrue(result in -6..-4)
    }

    @Test
    fun getMinutesRemaining_roundsUpWhen30SecondsOrMore() {
        val base = System.currentTimeMillis()
        val target = Date(base + TimeUnit.MINUTES.toMillis(3) + 30_500)
        val result = BusDataManager.getMinutesRemaining(target)
        assertEquals(4, result)
    }

    @Test
    fun getMinutesRemaining_roundsDownWhenLessThan30Seconds() {
        val base = System.currentTimeMillis()
        val target = Date(base + TimeUnit.MINUTES.toMillis(3) + 20_000)
        val result = BusDataManager.getMinutesRemaining(target)
        assertEquals(3, result)
    }

    @Test
    fun featuresToListItemData_mapsFeaturesCorrectly() {
        val features = listOf(
            Feature(
                routeId = 1,
                routeNameC = "1A",
                routeNameS = "1A",
                routeNameE = "1A",
                routeType = null,
                serviceMode = null,
                specialType = null,
                companyCode = "KMB",
                journeyTime = null,
                locStartNameC = "起点",
                locStartNameS = "起点",
                locStartNameE = "Start",
                locEndNameC = "终点",
                locEndNameS = "终点",
                locEndNameE = "End",
                fullFare = null
            )
        )
        val routeSeqMap = mapOf(1 to listOf(1, 2))
        val result = BusDataManager.featuresToListItemData(features, routeSeqMap, "zh")

        assertEquals(2, result.size)
        assertEquals(1, result[0].routeId)
        assertEquals(1, result[0].routeSeq)
        assertEquals("1A", result[0].stopNumber)
        assertEquals("起点 -> 终点", result[0].headline)
        assertEquals(2, result[1].routeSeq)
        assertEquals("终点 -> 起点", result[1].headline)
    }

    @Test
    fun routesToListItemData_mapsRoutesWithFeatures() {
        val features = listOf(
            Feature(
                routeId = 10,
                routeNameC = "2B",
                routeNameS = "2B",
                routeNameE = "2B",
                routeType = null,
                serviceMode = null,
                specialType = null,
                companyCode = "CTB",
                journeyTime = null,
                locStartNameC = "A",
                locStartNameS = "A",
                locStartNameE = "A",
                locEndNameC = "B",
                locEndNameS = "B",
                locEndNameE = "B",
                fullFare = null
            )
        )
        val routes = listOf(
            Route(id = 10, routeSeq = 1, stopSeq = 0, stopPickDrop = 0, stopId = 100)
        )
        val result = BusDataManager.routesToListItemData(routes, features, "en")

        assertEquals(1, result.size)
        assertEquals(10, result[0].routeId)
        assertEquals(1, result[0].routeSeq)
        assertEquals("2B", result[0].stopNumber)
        assertEquals("A -> B", result[0].headline)
    }

    @Test
    fun routesToListItemData_emptyRoutes_returnsEmptyList() {
        val result = BusDataManager.routesToListItemData(emptyList(), emptyList(), "zh")
        assertEquals(0, result.size)
    }
}
