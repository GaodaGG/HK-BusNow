package com.gg.busstation.feature.co

import com.gg.busstation.data.model.ETA
import com.gg.busstation.network.DataWrapper
import com.gg.busstation.network.KtorClient
import com.gg.busstation.network.StopReference

class CTB : Company {
    override suspend fun getETA(
        routeName: String,
        routeSeq: Int,
        stopSeq: Int,
    ): List<ETA> {
        val stop = getStopId(routeName, routeSeq, stopSeq)
        val url = "$ROUTE_AND_STOP_TO_ETA_URL$stop/$routeName"
        val response: DataWrapper<List<ETA>> = KtorClient.get(url)
        val bound = if (routeSeq == 1) "O" else "I"
        return response.data.filter { !it.time.isNullOrEmpty() && it.dir == bound }
    }

    override suspend fun getStopId(
        routeName: String,
        routeSeq: Int,
        stopSeq: Int,
    ): String {
        val bound = if (routeSeq == 2) "inbound" else "outbound"
        val url = "$ROUTE_TO_STOP_URL$routeName/$bound"
        val response: DataWrapper<List<StopReference>> = KtorClient.get(url)
        return response.data[stopSeq].stop
    }

    companion object {
        const val ROUTE_TO_STOP_URL = "https://rt.data.gov.hk/v2/transport/citybus/route-stop/ctb/"
        const val ROUTE_AND_STOP_TO_ETA_URL = "https://rt.data.gov.hk/v2/transport/citybus/eta/ctb/"
    }
}
