package com.gg.busstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gg.busstation.BusDataManager
import com.gg.busstation.InitProgress
import com.gg.busstation.SettingsManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val systemThemeColor: Boolean = false,
    val darkTheme: String = "auto",
    val updateDataCycleDays: Long = 7,
    val autoUpdateApp: Boolean = true,
    val isUpdatingData: Boolean = false
)

class SettingsViewModel(
    private val settingsManager: SettingsManager,
    private val busDataManager: BusDataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            systemThemeColor = settingsManager.isSystemThemeColor(),
            darkTheme = settingsManager.getDarkTheme(),
            updateDataCycleDays = settingsManager.getUpdateDataCycleTime() / (24 * 60 * 60 * 1000),
            autoUpdateApp = settingsManager.isAutoUpdateApp()
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _dataUpdateEvent = MutableSharedFlow<InitProgress>()
    val dataUpdateEvent: SharedFlow<InitProgress> = _dataUpdateEvent.asSharedFlow()

    fun updateDataNow() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingData = true)
            busDataManager.initData(true).collect { progress ->
                _dataUpdateEvent.emit(progress)
                if (progress is InitProgress.Finish) {
                    _uiState.value = _uiState.value.copy(isUpdatingData = false)
                }
            }
        }
    }

    fun setSystemThemeColor(enabled: Boolean) {
        settingsManager.setSystemThemeColor(enabled)
        _uiState.value = _uiState.value.copy(systemThemeColor = enabled)
    }

    fun setDarkTheme(value: String) {
        settingsManager.setDarkTheme(value)
        _uiState.value = _uiState.value.copy(darkTheme = value)
    }

    fun setUpdateDataCycle(days: Long) {
        settingsManager.setUpdateDataCycle(days)
        _uiState.value = _uiState.value.copy(updateDataCycleDays = days)
    }

    fun setAutoUpdateApp(enabled: Boolean) {
        settingsManager.setUpdateApp(enabled)
        _uiState.value = _uiState.value.copy(autoUpdateApp = enabled)
    }
}
