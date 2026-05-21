package com.gg.busstation.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gg.busstation.data.entity.CompanyEntity

@Dao
interface CompanyDao {
    @Query("SELECT code FROM company WHERE code = :code LIMIT 1")
    suspend fun exists(code: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(company: CompanyEntity)
}
