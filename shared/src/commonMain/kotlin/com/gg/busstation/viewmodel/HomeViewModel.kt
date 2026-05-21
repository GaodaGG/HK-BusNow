package com.gg.busstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gg.busstation.BusDataManager
import com.gg.busstation.data.mapper.toFeature
import com.gg.busstation.data.model.ListItemData
import com.gg.busstation.data.model.Route
import com.gg.busstation.data.repository.FeatureRepository
import com.gg.busstation.data.repository.HistoryRepository
import com.gg.busstation.data.repository.RouteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val items: List<ListItemData>) : HomeUiState()
    data object Empty : HomeUiState()
}

class HomeViewModel(
    private val historyRepository: HistoryRepository,
    private val featureRepository: FeatureRepository,
    private val routeRepository: RouteRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = flow {
        emit(HomeUiState.Loading)
        val history = historyRepository.getAllHistory()
        val routeIds = history.map { it.routeId }.distinct()
        val features = if (routeIds.isNotEmpty()) {
            featureRepository.getFeatures(routeIds).map { it.toFeature() }
        } else emptyList()
        val items = BusDataManager.routesToListItemData(
            routes = history.map { Route(it.routeId, it.routeSeq, 0, 0, 0) },
            features = features,
            language = "zh"
        )
        emit(if (items.isEmpty()) HomeUiState.Empty else HomeUiState.Success(items))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState.Loading)

    fun pin(routeId: Int, routeSeq: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.pinHistory(routeId, routeSeq)
        }
    }

    fun unpin(routeId: Int, routeSeq: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.unpinHistory(routeId, routeSeq)
        }
    }

    fun delete(routeId: Int, routeSeq: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.delete(routeId, routeSeq)
        }
    }
}
