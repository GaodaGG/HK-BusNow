package com.gg.busstation.data.model

data class Route(
    val id: Int,
    val routeSeq: Int,
    val stopSeq: Int,
    val stopPickDrop: Int,
    val stopId: Int
)
