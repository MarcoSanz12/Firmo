package com.marcosanz.firmo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.di.previewModules
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureScreenRoot
import com.marcosanz.firmo.feature.f00_home.HomeScreenRoot
import com.marcosanz.firmo.feature.f01_sign_document.SignDocumentScreenRoot
import com.marcosanz.firmo.feature.f02_my_signatures.MySignaturesScreenRoot
import com.marcosanz.firmo.feature.f03_legal_info.LegalDetailScreenRoot
import com.marcosanz.firmo.feature.f03_legal_info.LegalInfoScreenRoot
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.koin.compose.KoinApplicationPreview

/**
 * iOS and desktop have no reflection, so every [Route] must be registered
 * to save and restore the back stack.
 */
private val navSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Route.Home::class)
            subclass(Route.SignDocument::class)
            subclass(Route.MySignatures::class)
            subclass(Route.DrawSignature::class)
            subclass(Route.LegalInfo::class)
            subclass(Route.LegalDetail::class)
        }
    }
}

/**
 * App navigation host (Navigation 3). Each entry gets its own ViewModel store,
 * so screen ViewModels are cleared when their entry is popped.
 */
@Composable
fun FirmoNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(navSavedStateConfiguration, Route.Home)
    val navigateBack: () -> Unit = { backStack.removeLastOrNull() }
    val transitions = rememberFirmoNavTransitions()
    // One-off tasks rise from below instead of using the default horizontal transition.
    val taskTransitions = NavDisplay.transitionSpec { transitions.riseIn() } +
        NavDisplay.popTransitionSpec { transitions.sinkOut() } +
        NavDisplay.predictivePopTransitionSpec { transitions.sinkOut() }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = navigateBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { transitions.sharedAxis(forward = true) },
        popTransitionSpec = { transitions.sharedAxis(forward = false) },
        predictivePopTransitionSpec = { transitions.sharedAxis(forward = false) },
        entryProvider = entryProvider {
            entry<Route.Home> {
                HomeScreenRoot(
                    onNavigateToSignDocument = { backStack.add(Route.SignDocument) },
                    onNavigateToMySignatures = { backStack.add(Route.MySignatures) },
                    onNavigateToLegalInfo = { backStack.add(Route.LegalInfo) },
                )
            }
            entry<Route.SignDocument> {
                SignDocumentScreenRoot(
                    onNavigateBack = navigateBack,
                    // Drop everything above the main menu (the root entry).
                    onNavigateToHome = { while (backStack.size > 1) backStack.removeLastOrNull() },
                    onNavigateToDrawSignature = { backStack.add(Route.DrawSignature()) },
                )
            }
            entry<Route.MySignatures> {
                MySignaturesScreenRoot(
                    onNavigateBack = navigateBack,
                    onNavigateToDrawSignature = { backStack.add(Route.DrawSignature()) },
                    onNavigateToEditSignature = { id -> backStack.add(Route.DrawSignature(id)) },
                )
            }
            entry<Route.DrawSignature>(metadata = taskTransitions) { route ->
                DrawSignatureScreenRoot(signatureId = route.signatureId, onNavigateBack = navigateBack)
            }
            entry<Route.LegalInfo> {
                LegalInfoScreenRoot(
                    onNavigateBack = navigateBack,
                    onNavigateToDetail = { tab -> backStack.add(Route.LegalDetail(tab)) },
                )
            }
            entry<Route.LegalDetail> { route ->
                LegalDetailScreenRoot(initialTab = route.tab, onNavigateBack = navigateBack)
            }
        },
    )
}

@Preview
@Composable
private fun FirmoNavDisplayPreview() {
    KoinApplicationPreview(application = { modules(previewModules(SignaturePreviewData.signatures)) }) {
        FirmoTheme {
            FirmoNavDisplay()
        }
    }
}
