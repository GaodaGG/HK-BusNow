package com.gg.busstation.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "features",
    indices = [
        Index(value = ["companyCode"], name = "index_features_companyCode"),
        Index(value = ["routeNameC", "routeNameS", "routeNameE"], name = "index_features_routeName")
    ]
)
data class FeatureEntity(
    @PrimaryKey
    val routeId: Int,
    val routeNameC: String?,
    val routeNameS: String?,
    val routeNameE: String?,
    val routeType: Int?,
    val serviceMode: String?,
    val specialType: Int?,
    val companyCode: String?,
    val journeyTime: Int?,
    val locStartNameC: String?,
    val locStartNameS: String?,
    val locStartNameE: String?,
    val locEndNameC: String?,
    val locEndNameS: String?,
    val locEndNameE: String?,
    val fullFare: Double?
)
