package com.gg.busstation.feature.co

import com.gg.busstation.data.model.ETA
import com.gg.busstation.network.DataWrapper
import com.gg.busstation.network.KtorClient
import com.gg.busstation.network.StopReference

class KMB : Company {

    override suspend fun getETA(routeName: String, routeSeq: Int, stopSeq: Int): List<ETA> {
        val stopId = getStopId(routeName, routeSeq, stopSeq)
        val url = "$ROUTE_AND_STOP_TO_ETA_URL$stopId/$routeName/1"
        val response: DataWrapper<List<ETA>> = KtorClient.get(url)
        val bound = if (routeSeq == 1) "O" else "I"
        return response.data.filter { it.time != null && it.dir == bound }
    }

    override suspend fun getStopId(routeName: String, routeSeq: Int, stopSeq: Int): String {
        val bound = if (routeSeq == 1) "outbound" else "inbound"
        val url = "$ROUTE_TO_STOP_URL$routeName/$bound/1"
        val response: DataWrapper<List<StopReference>> = KtorClient.get(url)
        return response.data[stopSeq].stop
    }

    companion object {
        const val ROUTE_AND_STOP_TO_ETA_URL = "https://data.etabus.gov.hk/v1/transport/kmb/eta/"
        const val ROUTE_TO_STOP_URL = "https://data.etabus.gov.hk/v1/transport/kmb/route-stop/"
    }
}
