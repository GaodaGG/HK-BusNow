package com.gg.busstation.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CloudFeature(
    val type: String?,
    val geometry: Geometry?,
    val properties: Properties?
) {
    @Serializable
    data class Geometry(
        val type: String?,
        val coordinates: List<Double>?
    )

    @Serializable
    data class Properties(
        val routeId: Int,
        val routeNameC: String?,
        val routeNameS: String?,
        val routeNameE: String?,
        val routeType: Int,
        val serviceMode: String?,
        val specialType: Int,
        val companyCode: String?,
        val journeyTime: Int,
        val locStartNameC: String?,
        val locStartNameS: String?,
        val locStartNameE: String?,
        val locEndNameC: String?,
        val locEndNameS: String?,
        val locEndNameE: String?,
        val fullFare: Double,
        val routeSeq: Int,
        val stopSeq: Int,
        val stopId: Int,
        val stopPickDrop: Int,
        val stopNameC: String?,
        val stopNameS: String?,
        val stopNameE: String?
    )
}
