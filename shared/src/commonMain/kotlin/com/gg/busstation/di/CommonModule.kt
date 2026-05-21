package com.gg.busstation.di

import com.gg.busstation.BusDataManager
import com.gg.busstation.SettingsManager
import com.gg.busstation.data.AppDatabase
import com.gg.busstation.data.repository.CompanyRepository
import com.gg.busstation.data.repository.FareRepository
import com.gg.busstation.data.repository.FeatureRepository
import com.gg.busstation.data.repository.HistoryRepository
import com.gg.busstation.data.repository.RouteRepository
import com.gg.busstation.data.repository.SettingsRepository
import com.gg.busstation.data.repository.StopRepository
import com.gg.busstation.feature.CompanyManager
import com.gg.busstation.feature.FareManager
import com.gg.busstation.feature.FeatureManager
import com.gg.busstation.platform.PlatformDatabaseBuilder
import com.gg.busstation.viewmodel.AppViewModel
import com.gg.busstation.viewmodel.HomeViewModel
import com.gg.busstation.viewmodel.SearchViewModel
import com.gg.busstation.viewmodel.SettingsViewModel
import com.gg.busstation.viewmodel.StopViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun commonModule(): Module = module {
    single { get<PlatformDatabaseBuilder>().build() }
    single { get<AppDatabase>().featureDao() }
    single { get<AppDatabase>().routeDao() }
    single { get<AppDatabase>().stopDao() }
    single { get<AppDatabase>().companyDao() }
    single { get<AppDatabase>().historyDao() }
    single { get<AppDatabase>().fareDao() }
    single { get<AppDatabase>().settingsDao() }

    single { FeatureRepository(get()) }
    single { RouteRepository(get()) }
    single { StopRepository(get()) }
    single { CompanyRepository(get()) }
    single { HistoryRepository(get()) }
    single { FareRepository(get()) }
    single { SettingsRepository(get()) }

    single { FeatureManager(get(), get(), get()) }
    single { FareManager(get()) }
    single { SettingsManager(get()) }
    single { BusDataManager(get(), CompanyManager, get(), get(), get()) }

    viewModel { AppViewModel(get()) }
    factory { HomeViewModel(get(), get(), get()) }
    factory { SearchViewModel(get(), get()) }
    factory { SettingsViewModel(get(), get()) }
    factory { (routeId: Int, routeSeq: Int, companyCode: String) ->
        StopViewModel(routeId, routeSeq, companyCode, get(), get(), get(), get(), get())
    }
}
