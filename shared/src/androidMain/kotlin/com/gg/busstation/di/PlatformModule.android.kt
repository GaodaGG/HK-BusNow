package com.gg.busstation.di

import android.content.Context
import com.gg.busstation.platform.PlatformDatabaseBuilder
import com.gg.busstation.platform.PlatformLocationProvider
import com.gg.busstation.platform.PlatformNotificationManager
import com.gg.busstation.platform.PlatformReminderScheduler
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.dsl.module

fun platformModule() = module {
    single { PlatformDatabaseBuilder(get()) }
    single { PlatformLocationProvider(get()) }
    single { PlatformNotificationManager(get()) }
    single { PlatformReminderScheduler(get()) }
    single<Settings> {
        SharedPreferencesSettings(get<Context>().getSharedPreferences("busstation_prefs", Context.MODE_PRIVATE))
    }
}
