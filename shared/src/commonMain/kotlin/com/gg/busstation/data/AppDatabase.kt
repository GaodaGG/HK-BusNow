package com.gg.busstation.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.gg.busstation.data.dao.CompanyDao
import com.gg.busstation.data.dao.FareDao
import com.gg.busstation.data.dao.FeatureDao
import com.gg.busstation.data.dao.HistoryDao
import com.gg.busstation.data.dao.RouteDao
import com.gg.busstation.data.dao.SettingsDao
import com.gg.busstation.data.dao.StopDao
import com.gg.busstation.data.entity.CompanyEntity
import com.gg.busstation.data.entity.FareEntity
import com.gg.busstation.data.entity.FeatureEntity
import com.gg.busstation.data.entity.HistoryEntity
import com.gg.busstation.data.entity.RouteEntity
import com.gg.busstation.data.entity.SettingEntity
import com.gg.busstation.data.entity.StopEntity

@Database(
    entities = [
        FeatureEntity::class,
        RouteEntity::class,
        StopEntity::class,
        CompanyEntity::class,
        HistoryEntity::class,
        FareEntity::class,
        SettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun featureDao(): FeatureDao
    abstract fun routeDao(): RouteDao
    abstract fun stopDao(): StopDao
    abstract fun companyDao(): CompanyDao
    abstract fun historyDao(): HistoryDao
    abstract fun fareDao(): FareDao
    abstract fun settingsDao(): SettingsDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase>
