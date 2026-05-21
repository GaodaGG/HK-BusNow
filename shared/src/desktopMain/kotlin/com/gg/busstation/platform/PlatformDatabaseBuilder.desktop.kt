package com.gg.busstation.platform

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.gg.busstation.data.AppDatabase
import java.io.File

actual class PlatformDatabaseBuilder {
    actual fun build(): AppDatabase {
        val dbFile = File(System.getProperty("java.io.tmpdir"), "busstation_userdata.db")
        println("[PlatformDatabaseBuilder] Desktop db path=${dbFile.absolutePath}")
        return Room.databaseBuilder<AppDatabase>(dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .build()
    }
}
