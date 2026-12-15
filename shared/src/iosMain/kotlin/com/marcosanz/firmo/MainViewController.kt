package com.marcosanz.firmo

import androidx.compose.ui.window.ComposeUIViewController
import com.marcosanz.firmo.di.iosPlatformModule

fun MainViewController() = ComposeUIViewController { App(platformModule = iosPlatformModule) }
