package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.FareDao
import com.gg.busstation.data.entity.FareEntity

class FareRepository(private val dao: FareDao) {
    suspend fun exists(routeId: Int, routeSeq: Int): Boolean = dao.exists(routeId, routeSeq) != null

    suspend fun insert(fare: FareEntity) = dao.insert(fare)

    suspend fun getFare(routeId: Int, routeSeq: Int): String? = dao.getFare(routeId, routeSeq)
}
