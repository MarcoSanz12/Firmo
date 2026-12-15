package com.marcosanz.firmo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.marcosanz.firmo.di.desktopPlatformModule
import io.github.vinceglb.filekit.FileKit

fun main() {
    // FileKit needs an app id on desktop to resolve its per-app directories (cache, files).
    FileKit.init(appId = "Firmo")
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Firmo",
        ) {
            App(platformModule = desktopPlatformModule)
        }
    }
}
