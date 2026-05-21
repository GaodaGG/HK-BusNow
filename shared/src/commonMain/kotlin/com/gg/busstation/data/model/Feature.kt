package com.gg.busstation.data.model

data class Feature(
    val routeId: Int,
    val routeNameC: String?,
    val routeNameS: String?,
    val routeNameE: String?,
    val routeType: Int?,
    val serviceMode: String?,
    val specialType: Int?,
    val companyCode: String?,
    val journeyTime: Int?,
    val locStartNameC: String?,
    val locStartNameS: String?,
    val locStartNameE: String?,
    val locEndNameC: String?,
    val locEndNameS: String?,
    val locEndNameE: String?,
    val fullFare: Double?
) {
    fun getRouteName(language: String): String {
        return when (language) {
            "en" -> routeNameE
            "zh" -> routeNameC
            else -> routeNameS
        } ?: ""
    }

    fun getStartName(language: String): String {
        return when (language) {
            "en" -> locStartNameE
            "zh" -> locStartNameC
            else -> locStartNameS
        } ?: ""
    }

    fun getEndName(language: String): String {
        return when (language) {
            "en" -> locEndNameE
            "zh" -> locEndNameC
            else -> locEndNameS
        } ?: ""
    }
}
