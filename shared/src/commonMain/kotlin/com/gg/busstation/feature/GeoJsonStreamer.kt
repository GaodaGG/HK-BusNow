package com.gg.busstation.feature

import com.gg.busstation.data.model.CloudFeature

expect suspend fun streamGeoJsonFeatures(url: String, onFeature: suspend (CloudFeature) -> Unit)
