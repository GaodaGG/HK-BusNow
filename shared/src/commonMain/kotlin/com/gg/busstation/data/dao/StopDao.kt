package com.gg.busstation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gg.busstation.data.entity.StopEntity

@Dao
interface StopDao {
    @Query("SELECT id FROM stops WHERE id = :stopId LIMIT 1")
    suspend fun exists(stopId: Int): Int?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(stop: StopEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(stops: List<StopEntity>)

    @Query("SELECT * FROM stops WHERE id = :stopId LIMIT 1")
    suspend fun getStop(stopId: Int): StopEntity?

    @Query("SELECT * FROM stops WHERE id IN (:stopIds)")
    suspend fun getStops(stopIds: List<Int>): List<StopEntity>
}
