package com.gg.busstation.data.entity

import androidx.room.Entity

@Entity(
    tableName = "fares",
    primaryKeys = ["routeId", "routeSeq"]
)
data class FareEntity(
    val routeId: Int,
    val routeSeq: Int,
    val fare: String?
)
