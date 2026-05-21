package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.StopDao
import com.gg.busstation.data.entity.StopEntity

class StopRepository(private val dao: StopDao) {
    suspend fun exists(stopId: Int): Boolean = dao.exists(stopId) != null

    suspend fun insert(stop: StopEntity) = dao.insert(stop)

    suspend fun insert(stops: List<StopEntity>) = dao.insert(stops)

    suspend fun getStop(stopId: Int): StopEntity? = dao.getStop(stopId)

    suspend fun getStops(stopIds: List<Int>): List<StopEntity> = dao.getStops(stopIds)
}
