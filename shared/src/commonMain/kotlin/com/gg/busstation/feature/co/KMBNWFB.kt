package com.gg.busstation.feature.co

import com.gg.busstation.data.model.ETA

class KMBNWFB : Company {
    private val kmb = KMB()
    private val nwfb = NWFB()

    override suspend fun getETA(routeName: String, routeSeq: Int, stopSeq: Int): List<ETA> {
        val kmbEtas = kmb.getETA(routeName, routeSeq, stopSeq)
        val nwfbEtas = nwfb.getETA(routeName, routeSeq, stopSeq)
        if (kmbEtas.isEmpty() && nwfbEtas.isEmpty()) {
            return emptyList()
        }
        return (kmbEtas + nwfbEtas).sortedBy { it.time }
    }

    override suspend fun getStopId(routeName: String, routeSeq: Int, stopSeq: Int): String {
        return kmb.getStopId(routeName, routeSeq, stopSeq) + "," + nwfb.getStopId(routeName, routeSeq, stopSeq)
    }
}
