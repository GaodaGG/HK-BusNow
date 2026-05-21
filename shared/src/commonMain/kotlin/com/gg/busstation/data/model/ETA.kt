package com.gg.busstation.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ETA(
    val co: String?,
    val route: String?,
    val service_type: Int,
    val seq: Int,
    val eta_seq: Int,
    @SerialName("eta")
    val time: String?,
    val dest_en: String?,
    val dest_tc: String?,
    val dest_sc: String?,
    val rmk_en: String?,
    val rmk_tc: String?,
    val rmk_sc: String?,
    val data_timestamp: String?,
    val dir: String? = null
) {
    fun getDest(language: String): String {
        return when (language) {
            "en" -> dest_en
            "zh" -> dest_tc
            else -> dest_sc
        } ?: ""
    }

    fun getRmk(language: String): String {
        return when (language) {
            "en" -> rmk_en
            "zh" -> rmk_tc
            else -> rmk_sc
        } ?: ""
    }
}
