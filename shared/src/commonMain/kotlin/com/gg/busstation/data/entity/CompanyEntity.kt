package com.gg.busstation.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "company")
data class CompanyEntity(
    @PrimaryKey
    val code: String,
    val nameC: String?,
    val nameS: String?,
    val nameE: String?
)
