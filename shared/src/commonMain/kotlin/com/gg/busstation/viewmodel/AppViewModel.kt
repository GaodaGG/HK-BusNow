package com.gg.busstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gg.busstation.BusDataManager
import com.gg.busstation.InitProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AppViewModel(
    private val busDataManager: BusDataManager
) : ViewModel() {

    val initState: StateFlow<InitProgress> = busDataManager.initData(false)
        .stateIn(viewModelScope, SharingStarted.Eagerly, InitProgress.Start)
}
