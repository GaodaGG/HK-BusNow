package com.gg.busStation

import android.app.Application
import com.gg.busstation.di.commonModule
import com.gg.busstation.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BusStationApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BusStationApplication)
            modules(commonModule() + platformModule())
        }
    }
}
