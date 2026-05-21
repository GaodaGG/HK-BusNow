package com.gg.busstation

import com.gg.busstation.data.model.Feature
import com.gg.busstation.data.model.ListItemData
import com.gg.busstation.data.model.Route
import com.gg.busstation.data.repository.CompanyRepository
import com.gg.busstation.feature.CompanyManager
import com.gg.busstation.feature.FareManager
import com.gg.busstation.feature.FeatureManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.Date
import java.util.concurrent.TimeUnit

sealed class InitProgress {
    data object Start : InitProgress()

    data class Progress(
        val current: Int,
        val total: Int,
        val tip: String,
    ) : InitProgress()

    data class Finish(
        val success: Boolean,
    ) : InitProgress()
}

class BusDataManager(
    private val settingsManager: SettingsManager,
    private val companyManager: CompanyManager,
    private val featureManager: FeatureManager,
    private val fareManager: FareManager,
    private val companyRepository: CompanyRepository,
) {
    fun initData(updateNow: Boolean): Flow<InitProgress> =
        flow {
            println("[BusDataManager] initData start, updateNow=$updateNow")
            emit(InitProgress.Start)

            if (!updateNow) {
                val lastUpdateTime = settingsManager.getLastUpdateTime()
                val updateDataCycleTime = settingsManager.getUpdateDataCycleTime()
                val isInit = settingsManager.isInit()
                println("[BusDataManager] skip check: isInit=$isInit, lastUpdate=$lastUpdateTime, cycle=$updateDataCycleTime")
                if (isInit && System.currentTimeMillis() <= lastUpdateTime + updateDataCycleTime) {
                    println("[BusDataManager] skip init — within update cycle")
                    emit(InitProgress.Finish(true))
                    return@flow
                }
            }

            val max = 2

            println("[BusDataManager] saving companies...")
            companyManager.saveCompanies(companyRepository)
            println("[BusDataManager] companies saved")

            emit(InitProgress.Progress(0, max, "Fetching bus data..."))
            println("[BusDataManager] syncing features...")
            featureManager.syncFeatures()
            println("[BusDataManager] features synced")

            emit(InitProgress.Progress(1, max, "Fetching fare data..."))
            println("[BusDataManager] saving fares...")
            fareManager.saveFares()
            println("[BusDataManager] fares saved")

            emit(InitProgress.Progress(max, max, "Done"))
            settingsManager.setInit(true)
            settingsManager.setLastUpdateTime(System.currentTimeMillis())
            println("[BusDataManager] initData finished successfully")
            emit(InitProgress.Finish(true))
        }.catch { e ->
            println("[BusDataManager] initData FAILED: ${e::class.simpleName}: ${e.message}")
            e.printStackTrace()
            emit(InitProgress.Finish(false))
        }.flowOn(Dispatchers.IO)

    companion object {
        fun getMinutesRemaining(targetDate: Date): Long {
            val now = Date()
            val diff = targetDate.time - now.time
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            val remainder = diff % TimeUnit.MINUTES.toMillis(1)
            return if (remainder >= 30_000) minutes + 1 else minutes
        }

        fun featuresToListItemData(
            features: List<Feature>,
            routeSeqMap: Map<Int, List<Int>>,
            language: String,
        ): List<ListItemData> =
            features.distinctBy { it.routeId }.flatMap { feature ->
                val seqs = routeSeqMap[feature.routeId]?.distinct() ?: emptyList()
                seqs.map { seq -> createListItemData(feature, seq, language) }
            }

        fun routesToListItemData(
            routes: List<Route>,
            features: List<Feature>,
            language: String,
        ): List<ListItemData> {
            if (routes.isEmpty()) return emptyList()
            val featureMap = features.associateBy { it.routeId }
            return routes.mapNotNull { route ->
                featureMap[route.id]?.let { feature ->
                    createListItemData(feature, route.routeSeq, language)
                }
            }
        }

        private fun createListItemData(
            feature: Feature,
            bound: Int,
            language: String,
        ): ListItemData {
            val start =
                if (bound == FeatureManager.OUTBOUND) {
                    feature.getStartName(language)
                } else {
                    feature.getEndName(
                        language,
                    )
                }
            val end =
                if (bound == FeatureManager.OUTBOUND) {
                    feature.getEndName(language)
                } else {
                    feature.getStartName(
                        language,
                    )
                }
            val headline =
                buildString {
                    append(start)
                    if (length > 20) append(" ->\n") else append(" -> ")
                    append(end)
                }
            val companyEnum = CompanyManager.getCompanyByCode(feature.companyCode ?: "")
            return ListItemData(
                routeId = feature.routeId,
                co = feature.companyCode ?: "",
                stopNumber = feature.getRouteName(language),
                headline = headline,
                context = "",
                routeSeq = bound,
                serviceType = feature.serviceMode,
                tips = companyEnum.getName(language),
            )
        }
    }
}
