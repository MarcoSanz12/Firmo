package com.marcosanz.firmo

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.di.appModules
import com.marcosanz.firmo.di.previewModules
import com.marcosanz.firmo.navigation.FirmoNavDisplay
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import org.koin.compose.KoinApplication
import org.koin.compose.KoinApplicationPreview
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration

/**
 * Common UI entry point, shared by Android, iOS and desktop.
 * Koin is started here once for all three platforms.
 *
 * @param platformModule platform dependencies (database location, Android context…).
 */
@Composable
fun App(platformModule: Module) {
    KoinApplication(configuration = koinConfiguration { modules(appModules + platformModule) }) {
        FirmoTheme {
            FirmoNavDisplay()
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    // Previews must not start the global Koin instance nor open the real database.
    KoinApplicationPreview(application = { modules(previewModules(SignaturePreviewData.signatures)) }) {
        FirmoTheme {
            FirmoNavDisplay()
        }
    }
}
