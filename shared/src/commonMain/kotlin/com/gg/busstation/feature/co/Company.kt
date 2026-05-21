package com.gg.busstation.feature.co

import com.gg.busstation.data.model.ETA

interface Company {
    suspend fun getETA(routeName: String, routeSeq: Int, stopSeq: Int): List<ETA>
    suspend fun getStopId(routeName: String, routeSeq: Int, stopSeq: Int): String
}
