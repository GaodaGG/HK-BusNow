package com.gg.busstation.network

import kotlinx.serialization.Serializable

@Serializable
data class StopReference(
    val stop: String
)
