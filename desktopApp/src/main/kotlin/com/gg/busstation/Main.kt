package com.gg.busstation

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.gg.busstation.di.commonModule
import com.gg.busstation.di.platformModule
import com.gg.busstation.ui.App
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(commonModule() + platformModule())
    }
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "BusStation",
        ) {
            App()
        }
    }
}
