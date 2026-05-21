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
    val autoUpdateApp: Boolean = true,
    val updateDataCycleDays: Long = 7,
    val isUpdatingData: Boolean = false
)

class SettingsViewModel(
    private val settingsManager: SettingsManager,
    private val busDataManager: BusDataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            autoUpdateApp = settingsManager.isAutoUpdateApp(),
            updateDataCycleDays = settingsManager.getUpdateDataCycleTime() / (24 * 60 * 60 * 1000)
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

    fun setAutoUpdateApp(enabled: Boolean) {
        settingsManager.setUpdateApp(enabled)
        _uiState.value = _uiState.value.copy(autoUpdateApp = enabled)
    }

    fun setUpdateDataCycle(days: Long) {
        // multiplatform-settings 没有直接存储字符串的方法，这里暂不实现持久化
        _uiState.value = _uiState.value.copy(updateDataCycleDays = days)
    }
}
