package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.FeatureDao
import com.gg.busstation.data.entity.FeatureEntity

class FeatureRepository(private val dao: FeatureDao) {
    suspend fun exists(routeId: Int): Boolean = dao.exists(routeId) != null

    suspend fun insert(feature: FeatureEntity) = dao.insert(feature)

    suspend fun insert(features: List<FeatureEntity>) = dao.insert(features)

    suspend fun getFeature(routeId: Int): FeatureEntity? = dao.getFeature(routeId)

    suspend fun getFeatureByName(routeName: String): FeatureEntity? = dao.getFeatureByName(routeName)

    suspend fun getFeaturesByCompany(companyCode: String): List<FeatureEntity> = dao.getFeaturesByCompany(companyCode)

    suspend fun getFeatures(routeIds: List<Int>): List<FeatureEntity> = dao.getFeatures(routeIds)

    suspend fun fuzzySearch(prefix: String): List<FeatureEntity> = dao.fuzzySearch("$prefix%")

    suspend fun getNthCharacters(prefix: String, index: Int, excludeCompany: String): List<String> =
        dao.getNthCharacters("$prefix%", index, excludeCompany)
}
