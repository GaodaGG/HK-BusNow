package com.gg.busstation.data.model

data class CompanyData(
    val code: String,
    val nameC: String?,
    val nameS: String?,
    val nameE: String?
) {
    fun getName(language: String): String {
        return when (language) {
            "en" -> nameE
            "zh" -> nameC
            else -> nameS
        } ?: ""
    }
}
