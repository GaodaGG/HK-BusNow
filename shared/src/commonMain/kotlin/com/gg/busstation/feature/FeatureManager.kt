package com.gg.busstation.feature

import com.gg.busstation.data.entity.FeatureEntity
import com.gg.busstation.data.entity.RouteEntity
import com.gg.busstation.data.entity.StopEntity
import com.gg.busstation.data.model.CloudFeature
import com.gg.busstation.data.repository.FeatureRepository
import com.gg.busstation.data.repository.RouteRepository
import com.gg.busstation.data.repository.StopRepository
class FeatureManager(
    private val featureRepository: FeatureRepository,
    private val stopRepository: StopRepository,
    private val routeRepository: RouteRepository
) {
    suspend fun syncFeatures() {
        val urls = listOf(BUS_DATA_URL, GMB_DATA_URL)
        val batchSize = 10000

        for (url in urls) {
            println("[FeatureManager] streaming $url")
            var parsedFeatures = 0
            var parsedStops = 0
            var parsedRoutes = 0
            var insertedFeatures = 0
            var insertedStops = 0
            var insertedRoutes = 0

            var batchFeatures = mutableListOf<FeatureEntity>()
            var batchStops = mutableListOf<StopEntity>()
            var batchRoutes = mutableListOf<RouteEntity>()

            streamGeoJsonFeatures(url) { cloudFeature ->
                try {
                    batchFeatures.add(cloudFeature.toFeatureEntity())
                    batchStops.add(cloudFeature.toStopEntity())
                    batchRoutes.add(cloudFeature.toRouteEntity())
                    parsedFeatures++
                    parsedStops++
                    parsedRoutes++
                } catch (e: Exception) {
                    println("[FeatureManager] toEntity failed for feature: ${e.message}")
                    return@streamGeoJsonFeatures
                }

                if (batchFeatures.size >= batchSize) {
                    featureRepository.insert(batchFeatures)
                    stopRepository.insert(batchStops)
                    routeRepository.insert(batchRoutes)
                    insertedFeatures += batchFeatures.size
                    insertedStops += batchStops.size
                    insertedRoutes += batchRoutes.size
                    batchFeatures = mutableListOf()
                    batchStops = mutableListOf()
                    batchRoutes = mutableListOf()
                }
            }

            if (batchFeatures.isNotEmpty()) {
                featureRepository.insert(batchFeatures)
                stopRepository.insert(batchStops)
                routeRepository.insert(batchRoutes)
                insertedFeatures += batchFeatures.size
                insertedStops += batchStops.size
                insertedRoutes += batchRoutes.size
            }

            println("[FeatureManager] parsed $parsedFeatures features, $parsedStops stops, $parsedRoutes routes from $url")
            println("[FeatureManager] inserted $insertedFeatures features, $insertedStops stops, $insertedRoutes routes from $url")
        }
    }

    companion object {
        const val OUTBOUND = 1
        const val INBOUND = 2
        const val OUT = "outbound"
        const val IN = "inbound"
        private const val BUS_DATA_URL = "https://static.data.gov.hk/td/routes-fares-geojson/JSON_BUS.json"
        private const val GMB_DATA_URL = "https://static.data.gov.hk/td/routes-fares-geojson/JSON_GMB.json"

        fun getBoundString(bound: Int): String = if (bound == OUTBOUND) OUT else IN
    }
}

private fun CloudFeature.toFeatureEntity(): FeatureEntity {
    val p = properties ?: throw IllegalArgumentException("CloudFeature properties is null")
    return FeatureEntity(
        routeId = p.routeId,
        routeNameC = p.routeNameC,
        routeNameS = p.routeNameS,
        routeNameE = p.routeNameE,
        routeType = p.routeType,
        serviceMode = p.serviceMode,
        specialType = p.specialType,
        companyCode = p.companyCode,
        journeyTime = p.journeyTime,
        locStartNameC = p.locStartNameC,
        locStartNameS = p.locStartNameS,
        locStartNameE = p.locStartNameE,
        locEndNameC = p.locEndNameC,
        locEndNameS = p.locEndNameS,
        locEndNameE = p.locEndNameE,
        fullFare = p.fullFare
    )
}

private fun CloudFeature.toStopEntity(): StopEntity {
    val p = properties ?: throw IllegalArgumentException("CloudFeature properties is null")
    val g = geometry ?: throw IllegalArgumentException("CloudFeature geometry is null")
    val coords = g.coordinates ?: throw IllegalArgumentException("CloudFeature coordinates is null")
    return StopEntity(
        id = p.stopId,
        nameC = p.stopNameC,
        nameS = p.stopNameS,
        nameE = p.stopNameE,
        lat = coords[1],
        long = coords[0]
    )
}

private fun CloudFeature.toRouteEntity(): RouteEntity {
    val p = properties ?: throw IllegalArgumentException("CloudFeature properties is null")
    return RouteEntity(
        routeId = p.routeId,
        routeSeq = p.routeSeq,
        stopSeq = p.stopSeq,
        stopPickDrop = p.stopPickDrop,
        stopId = p.stopId
    )
}
