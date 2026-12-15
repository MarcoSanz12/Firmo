package com.marcosanz.firmo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.marcosanz.firmo.di.desktopPlatformModule

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Firmo",
    ) {
        App(platformModule = desktopPlatformModule)
    }
}
