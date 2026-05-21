package com.gg.busstation.feature.co

import com.gg.busstation.data.model.ETA

class KMBCTB : Company {
    private val kmb = KMB()
    private val ctb = CTB()

    override suspend fun getETA(routeName: String, routeSeq: Int, stopSeq: Int): List<ETA> {
        val ctbRouteSeq = if (routeSeq == 2) 1 else 2
        val kmbEtas = kmb.getETA(routeName, routeSeq, stopSeq)
        val ctbEtas = ctb.getETA(routeName, ctbRouteSeq, stopSeq)
        if (kmbEtas.isEmpty() && ctbEtas.isEmpty()) {
            return emptyList()
        }
        return (kmbEtas + ctbEtas).sortedBy { it.time }
    }

    override suspend fun getStopId(routeName: String, routeSeq: Int, stopSeq: Int): String {
        val ctbRouteSeq = if (routeSeq == 2) 1 else 2
        return kmb.getStopId(routeName, routeSeq, stopSeq) + "," + ctb.getStopId(routeName, ctbRouteSeq, stopSeq)
    }
}
