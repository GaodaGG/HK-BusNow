package com.gg.busstation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gg.busstation.data.entity.RouteEntity

@Dao
interface RouteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(route: RouteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routes: List<RouteEntity>)

    @Query("SELECT routeId, routeSeq FROM routes WHERE routeId = :routeId AND routeSeq = :routeSeq LIMIT 1")
    suspend fun exists(routeId: Int, routeSeq: Int): RouteSeq?

    @Query("SELECT * FROM routes WHERE routeId = :routeId AND routeSeq = :routeSeq ORDER BY stopSeq ASC")
    suspend fun getRoutes(routeId: Int, routeSeq: Int): List<RouteEntity>

    @Query("SELECT routeSeq FROM routes WHERE routeId = :routeId GROUP BY routeSeq")
    suspend fun getRouteSeq(routeId: Int): List<Int>

    @Query("SELECT routeId, routeSeq FROM routes WHERE routeId IN (:routeIds) GROUP BY routeId, routeSeq")
    suspend fun getRouteSeqs(routeIds: List<Int>): List<RouteSeq>
}

/**
 * 用于 getRouteSeqs 的投影结果
 */
data class RouteSeq(
    val routeId: Int,
    val routeSeq: Int
)
