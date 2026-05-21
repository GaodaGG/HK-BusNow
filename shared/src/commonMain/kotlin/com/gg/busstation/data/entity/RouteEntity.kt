package com.gg.busstation.data.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "routes",
    primaryKeys = ["routeId", "routeSeq", "stopSeq"],
    indices = [Index(value = ["stopId"], name = "index_routes_stopId")]
)
data class RouteEntity(
    val routeId: Int,
    val routeSeq: Int,
    val stopSeq: Int,
    val stopPickDrop: Int?,
    val stopId: Int?
)
