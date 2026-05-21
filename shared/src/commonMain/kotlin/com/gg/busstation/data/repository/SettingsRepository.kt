package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.SettingsDao
import com.gg.busstation.data.entity.SettingEntity

class SettingsRepository(private val dao: SettingsDao) {
    suspend fun exists(key: String): Boolean = dao.exists(key) != null

    suspend fun setValue(key: String, value: String) = dao.insert(SettingEntity(key, value))

    suspend fun getValue(key: String): String? = dao.getValue(key)

    suspend fun getValue(key: String, defaultValue: String): String = dao.getValue(key) ?: defaultValue
}
