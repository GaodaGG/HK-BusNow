package com.gg.busstation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gg.busstation.data.mapper.toFeature
import com.gg.busstation.data.mapper.toRoute
import com.gg.busstation.data.mapper.toStop
import com.gg.busstation.data.model.ETA
import com.gg.busstation.data.model.Location
import com.gg.busstation.data.model.Route
import com.gg.busstation.data.repository.FeatureRepository
import com.gg.busstation.data.repository.RouteRepository
import com.gg.busstation.data.repository.StopRepository
import com.gg.busstation.feature.CompanyManager
import com.gg.busstation.feature.FareManager
import com.gg.busstation.platform.PlatformLocationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

sealed class StopUiState {
    data object Loading : StopUiState()
    data class Success(
        val routes: List<Route>,
        val stops: List<com.gg.busstation.data.model.Stop>,
        val fares: List<String>,
        val feature: com.gg.busstation.data.model.Feature?,
        val nearestIndex: Int
    ) : StopUiState()
}

class StopViewModel(
    private val routeId: Int,
    private val routeSeq: Int,
    private val companyCode: String,
    private val routeRepository: RouteRepository,
    private val stopRepository: StopRepository,
    private val fareManager: FareManager,
    private val featureRepository: FeatureRepository,
    private val platformLocationProvider: PlatformLocationProvider
) : ViewModel() {

    val uiState: StateFlow<StopUiState> = flow {
        emit(StopUiState.Loading)
        val routes = routeRepository.getRoutes(routeId, routeSeq).map { it.toRoute() }
        val stopIds = routes.mapNotNull { it.stopId }.distinct()
        val stops = if (stopIds.isNotEmpty()) stopRepository.getStops(stopIds).map { it.toStop() } else emptyList()
        val feature = featureRepository.getFeature(routeId)?.toFeature()
        val route = routes.firstOrNull()
        val fares = if (route != null) {
            fareManager.getFares(
                Route(route.id, route.routeSeq, 0, 0, 0),
                stops.size
            ).toList()
        } else emptyList()
        val location = platformLocationProvider.getLocation()
        val nearestIndex = if (location != null) {
            findNearestStopIndex(stops, location)
        } else 0
        emit(StopUiState.Success(routes, stops, fares, feature, nearestIndex))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StopUiState.Loading)

    suspend fun getETA(stopSeq: Int): List<ETA> = withContext(Dispatchers.IO) {
        val feature = featureRepository.getFeature(routeId)?.toFeature() ?: return@withContext emptyList()
        val company = CompanyManager.getCompanyInstance(companyCode) ?: return@withContext emptyList()
        company.getETA(feature.getRouteName("en"), routeSeq, stopSeq)
    }

    private fun findNearestStopIndex(
        stops: List<com.gg.busstation.data.model.Stop>,
        location: Location
    ): Int {
        var minDistance = Double.MAX_VALUE
        var nearestIndex = 0
        for (i in stops.indices) {
            val stop = stops[i]
            val distance = platformLocationProvider.distance(
                Location(stop.lat, stop.lon),
                location
            )
            if (distance < minDistance) {
                minDistance = distance
                nearestIndex = i
            }
        }
        return nearestIndex
    }
}
