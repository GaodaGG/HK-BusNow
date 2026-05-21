package com.gg.busstation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gg.busstation.data.entity.FareEntity

@Dao
interface FareDao {
    @Query("SELECT * FROM fares WHERE routeId = :routeId AND routeSeq = :routeSeq LIMIT 1")
    suspend fun exists(routeId: Int, routeSeq: Int): FareEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fare: FareEntity)

    @Query("SELECT fare FROM fares WHERE routeId = :routeId AND routeSeq = :routeSeq LIMIT 1")
    suspend fun getFare(routeId: Int, routeSeq: Int): String?
}
