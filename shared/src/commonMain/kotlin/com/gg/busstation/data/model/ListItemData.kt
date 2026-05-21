package com.gg.busstation.data.model

data class ListItemData(
    val routeId: Int,
    val co: String?,
    val stopNumber: String?,
    val headline: String?,
    val context: String?,
    val routeSeq: Int,
    val serviceType: String?,
    val tips: String?
)
