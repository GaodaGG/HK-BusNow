package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.RouteDao
import com.gg.busstation.data.entity.RouteEntity

class RouteRepository(private val dao: RouteDao) {
    suspend fun insert(route: RouteEntity) = dao.insert(route)

    suspend fun insert(routes: List<RouteEntity>) = dao.insert(routes)

    suspend fun exists(routeId: Int, routeSeq: Int): Boolean = dao.exists(routeId, routeSeq) != null

    suspend fun getRoutes(routeId: Int, routeSeq: Int): List<RouteEntity> = dao.getRoutes(routeId, routeSeq)

    suspend fun getRouteSeq(routeId: Int): List<Int> = dao.getRouteSeq(routeId)

    suspend fun getRouteSeqs(routeIds: List<Int>): Map<Int, List<Int>> {
        return dao.getRouteSeqs(routeIds)
            .groupBy({ it.routeId }, { it.routeSeq })
    }
}
