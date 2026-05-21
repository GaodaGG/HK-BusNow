package com.gg.busstation.platform

import com.gg.busstation.data.AppDatabase

expect class PlatformDatabaseBuilder {
    fun build(): AppDatabase
}
