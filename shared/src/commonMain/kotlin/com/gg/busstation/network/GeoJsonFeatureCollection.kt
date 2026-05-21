package com.gg.busstation.network

import com.gg.busstation.data.model.CloudFeature
import kotlinx.serialization.Serializable

@Serializable
data class GeoJsonFeatureCollection(
    val type: String? = null,
    val features: List<CloudFeature> = emptyList()
)
