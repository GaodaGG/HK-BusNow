package com.gg.busstation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gg.busstation.data.entity.HistoryEntity

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: HistoryEntity)

    @Query("DELETE FROM history WHERE routeId = :routeId AND routeSeq = :routeSeq")
    suspend fun delete(routeId: Int, routeSeq: Int)

    @Query("SELECT * FROM history ORDER BY pinnedIndex DESC, timestamp DESC LIMIT 100")
    suspend fun getAllHistory(): List<HistoryEntity>

    @Query("SELECT MAX(pinnedIndex) FROM history")
    suspend fun getMaxPinnedIndex(): Int?

    @Query("SELECT pinnedIndex FROM history WHERE routeId = :routeId AND routeSeq = :routeSeq AND pinnedIndex > 0 LIMIT 1")
    suspend fun getPinnedIndex(routeId: Int, routeSeq: Int): Int?
}
