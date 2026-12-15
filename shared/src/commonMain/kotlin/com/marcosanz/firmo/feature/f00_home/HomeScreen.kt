package com.marcosanz.firmo.feature.f00_home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.feature.f00_home.ui.components.HomeCompactContent
import com.marcosanz.firmo.feature.f00_home.ui.components.HomeExpandedContent
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.components.FirmoTag
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.app_version_label
import com.marcosanz.firmo.resources.home_legal_info_description
import com.marcosanz.firmo.resources.ic_info
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraintsDefaults
import com.marcosanz.firmo.ui.preview.FormFactorPreviews
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Wires [HomeViewModel] to the UI: state → [HomeScreen], events → navigation callbacks.
 */
@Composable
fun HomeScreenRoot(
    onNavigateToSignDocument: () -> Unit,
    onNavigateToMySignatures: () -> Unit,
    onNavigateToLegalInfo: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            HomeEvent.NavigateToSignDocument -> onNavigateToSignDocument()
            HomeEvent.NavigateToMySignatures -> onNavigateToMySignatures()
            HomeEvent.NavigateToLegalInfo -> onNavigateToLegalInfo()
        }
    }

    HomeScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Stateless main menu. Uses a single column in portrait and two columns (brand | actions) when
 * the window is landscape and at least
 * [AdaptiveBoxWithConstraintsDefaults.expandedMinWidth] wide.
 */
@Composable
fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AdaptiveBoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            val expanded = this.expanded
            val pagePadding = if (expanded) {
                PaddingValues(horizontal = spacing.xl, vertical = spacing.lg)
            } else {
                PaddingValues(spacing.pageMargin)
            }

            Column(modifier = Modifier.fillMaxSize().padding(pagePadding)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    FirmoSmallIconButton(
                        icon = painterResource(Res.drawable.ic_info),
                        contentDescription = stringResource(Res.string.home_legal_info_description),
                        onClick = { onAction(HomeAction.OnLegalInfoClick) },
                    )
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val contentModifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = if (expanded) spacing.lg else spacing.xl)
                    if (expanded) {
                        HomeExpandedContent(state, onAction, contentModifier.widthIn(max = 896.dp))
                    } else {
                        HomeCompactContent(state, onAction, contentModifier.widthIn(max = 448.dp))
                    }
                }

                FirmoTag(text = stringResource(Res.string.app_version_label, state.appVersion))
            }
        }
    }
}

private val PreviewState = HomeState(signatureCount = 4, appVersion = "1.0.0")

@Preview
@Composable
private fun HomeScreenLightPreview() {
    FirmoTheme(darkTheme = false) {
        HomeScreen(state = PreviewState, onAction = {})
    }
}

@Preview
@Composable
private fun HomeScreenDarkPreview() {
    FirmoTheme(darkTheme = true) {
        HomeScreen(state = PreviewState, onAction = {})
    }
}

@FormFactorPreviews
@Composable
private fun HomeScreenFormFactorsPreview() {
    FirmoTheme(darkTheme = false) {
        HomeScreen(state = PreviewState, onAction = {})
    }
}
