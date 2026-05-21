package com.gg.busstation.di

import com.gg.busstation.platform.PlatformDatabaseBuilder
import com.gg.busstation.platform.PlatformLocationProvider
import com.gg.busstation.platform.PlatformNotificationManager
import com.gg.busstation.platform.PlatformReminderScheduler
import com.russhwolf.settings.PreferencesSettings
import com.russhwolf.settings.Settings
import org.koin.dsl.module
import java.util.prefs.Preferences

fun platformModule() = module {
    single { PlatformDatabaseBuilder() }
    single { PlatformLocationProvider() }
    single { PlatformNotificationManager() }
    single { PlatformReminderScheduler() }
    single<Settings> {
        PreferencesSettings(Preferences.userNodeForPackage(PlatformDatabaseBuilder::class.java))
    }
}
