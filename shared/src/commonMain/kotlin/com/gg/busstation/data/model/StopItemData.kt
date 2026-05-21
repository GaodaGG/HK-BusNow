package com.gg.busstation.data.model

data class StopItemData(
    val stopNumber: String?,
    val headline: String?,
    val context: String?,
    val bound: Int,
    val co: String?,
    val routeId: Int,
    val stopSeq: Int,
    val isOpen: Boolean = false
)
