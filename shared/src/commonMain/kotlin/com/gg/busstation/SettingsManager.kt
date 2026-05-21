package com.gg.busstation

import com.russhwolf.settings.Settings

class SettingsManager(private val settings: Settings) {
    fun setInit(isInit: Boolean) {
        settings.putBoolean(KEY_IS_INIT, isInit)
    }

    fun setLastUpdateTime(lastUpdateTime: Long) {
        settings.putLong(KEY_LAST_UPDATE_TIME, lastUpdateTime)
    }

    fun getLastUpdateTime(): Long {
        return settings.getLong(KEY_LAST_UPDATE_TIME, 0)
    }

    fun isInit(): Boolean {
        return settings.getBoolean(KEY_IS_INIT, false)
    }

    fun setUpdateApp(isAutoUpdate: Boolean) {
        settings.putBoolean(KEY_AUTO_UPDATE_APP, isAutoUpdate)
    }

    fun isAutoUpdateApp(): Boolean {
        return settings.getBoolean(KEY_AUTO_UPDATE_APP, true)
    }

    fun getUpdateDataCycleTime(): Long {
        val cycleD = settings.getString(KEY_UPDATE_DATA_CYCLE, "7")
        return cycleD.toLongOrNull()?.times(24 * 60 * 60 * 1000) ?: 7 * 24 * 60 * 60 * 1000
    }

    fun setUpdateDataCycle(days: Long) {
        settings.putString(KEY_UPDATE_DATA_CYCLE, days.toString())
    }

    fun isSystemThemeColor(): Boolean {
        return settings.getBoolean(KEY_SYSTEM_THEME_COLOR, false)
    }

    fun setSystemThemeColor(enabled: Boolean) {
        settings.putBoolean(KEY_SYSTEM_THEME_COLOR, enabled)
    }

    fun getDarkTheme(): String {
        return settings.getString(KEY_DARK_THEME, "auto")
    }

    fun setDarkTheme(value: String) {
        settings.putString(KEY_DARK_THEME, value)
    }

    companion object {
        private const val KEY_IS_INIT = "isInit"
        private const val KEY_LAST_UPDATE_TIME = "settings_update_data_lastUpdateTime"
        private const val KEY_AUTO_UPDATE_APP = "settings_update_app"
        private const val KEY_UPDATE_DATA_CYCLE = "settings_update_data_cycle"
        private const val KEY_SYSTEM_THEME_COLOR = "settings_system_theme"
        private const val KEY_DARK_THEME = "settings_dark_theme"
    }
}
