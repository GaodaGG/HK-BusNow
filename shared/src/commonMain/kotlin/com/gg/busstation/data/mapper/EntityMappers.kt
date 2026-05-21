package com.gg.busstation.data.mapper

import com.gg.busstation.data.entity.FeatureEntity
import com.gg.busstation.data.entity.RouteEntity
import com.gg.busstation.data.entity.StopEntity
import com.gg.busstation.data.model.Feature
import com.gg.busstation.data.model.Route
import com.gg.busstation.data.model.Stop

fun FeatureEntity.toFeature(): Feature = Feature(
    routeId = routeId,
    routeNameC = routeNameC,
    routeNameS = routeNameS,
    routeNameE = routeNameE,
    routeType = routeType,
    serviceMode = serviceMode,
    specialType = specialType,
    companyCode = companyCode,
    journeyTime = journeyTime,
    locStartNameC = locStartNameC,
    locStartNameS = locStartNameS,
    locStartNameE = locStartNameE,
    locEndNameC = locEndNameC,
    locEndNameS = locEndNameS,
    locEndNameE = locEndNameE,
    fullFare = fullFare
)

fun RouteEntity.toRoute(): Route = Route(
    id = routeId,
    routeSeq = routeSeq,
    stopSeq = stopSeq,
    stopPickDrop = stopPickDrop ?: 0,
    stopId = stopId ?: 0
)

fun StopEntity.toStop(): Stop = Stop(
    id = id,
    nameE = nameE,
    nameC = nameC,
    nameS = nameS,
    lat = lat,
    lon = long
)
