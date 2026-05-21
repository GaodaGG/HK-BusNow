package com.gg.busstation.feature

import com.gg.busstation.data.entity.FareEntity
import com.gg.busstation.data.model.Route
import com.gg.busstation.data.repository.FareRepository
import com.gg.busstation.network.KtorClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

class FareManager(private val fareRepository: FareRepository) {

    suspend fun saveFares() {
        println("[FareManager] fetching $DATA_URL")
        val responseText = KtorClient.client.get(DATA_URL).bodyAsText()
        println("[FareManager] response length=${responseText.length}")
        val lines = responseText.lineSequence()

        var lastRouteId = -1
        var lastBound = -1
        var lastFare = ""
        var startPickStop = -1
        var lastPickStop = -1
        val routeFare = StringBuilder()

        var insertedCount = 0
        var isFirstLine = true
        for (line in lines) {
            if (isFirstLine) {
                isFirstLine = false
                continue
            }
            if (line.isBlank()) continue

            val c1 = line.indexOf(',')
            if (c1 == -1) continue
            val c2 = line.indexOf(',', c1 + 1)
            if (c2 == -1) continue
            val c3 = line.indexOf(',', c2 + 1)
            if (c3 == -1) continue
            val c4 = line.indexOf(',', c3 + 1)
            if (c4 == -1) continue
            val c5 = line.indexOf(',', c4 + 1)

            if (c5 != -1) {
                val c6 = line.indexOf(',', c5 + 1)
                val endOfAgency = if (c6 == -1) line.length else c6
                if (isGMB(line, c5 + 1, endOfAgency)) {
                    continue
                }
            }

            val d1 = line.indexOf('-')
            val d2 = line.indexOf('-', d1 + 1)
            if (d1 == -1 || d2 == -1 || d1 > c1) continue

            val routeId = parseFastInt(line, 0, d1)
            val routeSeq = parseFastInt(line, d1 + 1, d2)
            val currentPickStop = parseFastInt(line, d2 + 1, c1)

            val fareStart = c1 + 1
            val fareEnd = c2

            if (lastRouteId != routeId || lastBound != routeSeq) {
                if (lastRouteId != -1) {
                    routeFare.append(startPickStop).append("-").append(lastPickStop)
                        .append(",").append(lastFare)
                    fareRepository.insert(FareEntity(lastRouteId, lastBound, routeFare.toString()))
                    insertedCount++
                }

                routeFare.setLength(0)
                lastRouteId = routeId
                lastBound = routeSeq
                startPickStop = currentPickStop
                lastPickStop = currentPickStop
                lastFare = line.substring(fareStart, fareEnd)
            }

            val fareChanged = !regionEquals(line, fareStart, fareEnd, lastFare)

            if (lastPickStop != currentPickStop && fareChanged) {
                routeFare.append(startPickStop).append("-").append(lastPickStop)
                    .append(",").append(lastFare).append(";")
                startPickStop = currentPickStop
                lastFare = line.substring(fareStart, fareEnd)
            }

            lastPickStop = currentPickStop
        }

        if (lastRouteId != -1) {
            routeFare.append(startPickStop).append("-").append(lastPickStop)
                .append(",").append(lastFare)
            fareRepository.insert(FareEntity(lastRouteId, lastBound, routeFare.toString()))
            insertedCount++
        }
        println("[FareManager] inserted $insertedCount fare records")
    }

    suspend fun getFares(route: Route, stopCount: Int): Array<String> {
        val stopFares = Array(stopCount) { "" }
        val fare = fareRepository.getFare(route.id, route.routeSeq) ?: return emptyArray()
        val fares = fare.split(";")
        for (s in fares) {
            val fareData = s.split(",")
            if (fareData.size < 2) continue
            val pickStopRange = fareData[0].split("-")
            if (pickStopRange.size < 2) continue
            val start = pickStopRange[0].toIntOrNull() ?: continue
            val end = pickStopRange[1].toIntOrNull() ?: continue
            if (end > stopCount) {
                stopFares.fill("")
                break
            }
            for (i in start..end) {
                if (i - 1 >= stopCount) {
                    stopFares[stopCount - 1] = ""
                    break
                }
                stopFares[i - 1] = fareData[1] + " HKD"
            }
        }
        return stopFares
    }

    companion object {
        private const val DATA_URL = "https://static.data.gov.hk/td/pt-headway-tc/fare_attributes.txt"
    }

    private fun parseFastInt(s: String, start: Int, end: Int): Int {
        var result = 0
        for (i in start until end) {
            val c = s[i]
            if (c in '0'..'9') {
                result = result * 10 + (c - '0')
            }
        }
        return result
    }

    private fun regionEquals(line: String, start: Int, end: Int, target: String): Boolean {
        val len = end - start
        if (len != target.length) return false
        for (i in 0 until len) {
            if (line[start + i] != target[i]) {
                return false
            }
        }
        return true
    }

    private fun isGMB(line: String, start: Int, end: Int): Boolean {
        if (end - start != 3) return false
        return line[start] == 'G' && line[start + 1] == 'M' && line[start + 2] == 'B'
    }
}
