package com.gg.busstation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gg.busstation.data.entity.FeatureEntity

@Dao
interface FeatureDao {
    @Query("SELECT routeId FROM features WHERE routeId = :routeId LIMIT 1")
    suspend fun exists(routeId: Int): Int?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(feature: FeatureEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(features: List<FeatureEntity>)

    @Query("SELECT * FROM features WHERE routeId = :routeId LIMIT 1")
    suspend fun getFeature(routeId: Int): FeatureEntity?

    @Query("SELECT * FROM features WHERE routeNameC = :routeName OR routeNameS = :routeName OR routeNameE = :routeName LIMIT 1")
    suspend fun getFeatureByName(routeName: String): FeatureEntity?

    @Query("SELECT * FROM features WHERE companyCode = :companyCode")
    suspend fun getFeaturesByCompany(companyCode: String): List<FeatureEntity>

    @Query("SELECT * FROM features WHERE routeId IN (:routeIds)")
    suspend fun getFeatures(routeIds: List<Int>): List<FeatureEntity>

    @Query("SELECT * FROM features WHERE routeNameC LIKE :prefix OR routeNameS LIKE :prefix OR routeNameE LIKE :prefix ORDER BY routeNameE LIMIT 100")
    suspend fun fuzzySearch(prefix: String): List<FeatureEntity>

    @Query("SELECT SUBSTR(routeNameE, :index, 1) AS char FROM features WHERE routeNameE LIKE :prefix AND LENGTH(routeNameE) >= :index AND companyCode <> :excludeCompany GROUP BY char ORDER BY char")
    suspend fun getNthCharacters(prefix: String, index: Int, excludeCompany: String): List<String>
}
