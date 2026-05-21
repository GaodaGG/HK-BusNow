package com.gg.busstation.feature.co

import com.gg.busstation.data.model.ETA

class LWBCTB : Company {
    private val lwb = LWB()
    private val ctb = CTB()

    override suspend fun getETA(routeName: String, routeSeq: Int, stopSeq: Int): List<ETA> {
        val lwbEtas = lwb.getETA(routeName, routeSeq, stopSeq)
        val ctbEtas = ctb.getETA(routeName, routeSeq, stopSeq)
        if (lwbEtas.isEmpty() && ctbEtas.isEmpty()) {
            return emptyList()
        }
        return (lwbEtas + ctbEtas).sortedBy { it.time }
    }

    override suspend fun getStopId(routeName: String, routeSeq: Int, stopSeq: Int): String {
        return lwb.getStopId(routeName, routeSeq, stopSeq) + "," + ctb.getStopId(routeName, routeSeq, stopSeq)
    }
}
