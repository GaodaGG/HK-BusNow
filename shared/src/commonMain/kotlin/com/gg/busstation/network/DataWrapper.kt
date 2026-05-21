package com.gg.busstation.network

import kotlinx.serialization.Serializable

@Serializable
data class DataWrapper<T>(
    val data: T
)
