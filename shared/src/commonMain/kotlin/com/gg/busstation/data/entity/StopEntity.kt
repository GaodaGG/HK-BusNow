package com.gg.busstation.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stops")
data class StopEntity(
    @PrimaryKey
    val id: Int,
    val nameC: String?,
    val nameS: String?,
    val nameE: String?,
    val lat: Double,
    val long: Double
)
