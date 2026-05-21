package com.gg.busstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gg.busstation.BusDataManager
import com.gg.busstation.data.mapper.toFeature
import com.gg.busstation.data.model.ListItemData
import com.gg.busstation.data.repository.FeatureRepository
import com.gg.busstation.data.repository.RouteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

sealed class SearchUiState {
    data object Empty : SearchUiState()
    data class Results(val items: List<ListItemData>) : SearchUiState()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val featureRepository: FeatureRepository,
    private val routeRepository: RouteRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val uiState: StateFlow<SearchUiState> = _query
        .debounce(300)
        .flatMapLatest { query ->
            flow {
                if (query.isEmpty()) {
                    emit(SearchUiState.Empty)
                } else {
                    val features = featureRepository.fuzzySearch(query).map { it.toFeature() }
                    val routeIds = features.map { it.routeId }
                    val routeSeqMap = if (routeIds.isNotEmpty()) {
                        routeRepository.getRouteSeqs(routeIds)
                    } else emptyMap()
                    val items = BusDataManager.featuresToListItemData(features, routeSeqMap, "zh")
                    emit(SearchUiState.Results(items))
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState.Empty)

    val validChars: StateFlow<List<String>> = _query
        .debounce(50)
        .flatMapLatest { query ->
            flow {
                val index = query.length + 1
                val chars = featureRepository.getNthCharacters(query, index, "")
                emit(chars)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun onKeyClick(key: String) {
        val current = _query.value
        val newText = when (key) {
            "delete" -> ""
            "backspace" -> if (current.isEmpty()) "" else current.dropLast(1)
            else -> current + key
        }
        _query.value = newText
    }
}
