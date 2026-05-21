package com.gg.busstation.platform

import android.content.Context
import androidx.room.Room
import com.gg.busstation.data.AppDatabase

actual class PlatformDatabaseBuilder(private val context: Context) {
    actual fun build(): AppDatabase {
        val dbFile = context.getDatabasePath("userdata.db")
        println("[PlatformDatabaseBuilder] Android db path=${dbFile.absolutePath}")
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "userdata.db"
        ).build()
    }
}
