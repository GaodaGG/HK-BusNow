package com.gg.busstation.data.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "history",
    primaryKeys = ["routeId", "routeSeq"],
    indices = [Index(value = ["timestamp"], name = "index_history_timestamp")]
)
data class HistoryEntity(
    val routeId: Int,
    val routeSeq: Int,
    val pinnedIndex: Int?,
    val timestamp: Long?
)
