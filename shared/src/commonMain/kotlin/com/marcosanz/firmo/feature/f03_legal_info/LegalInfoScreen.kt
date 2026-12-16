package com.marcosanz.firmo.feature.f03_legal_info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.feature.f03_legal_info.ui.LegalCard
import com.marcosanz.firmo.feature.f03_legal_info.ui.LegalPreviewData
import com.marcosanz.firmo.feature.f03_legal_info.ui.LegalSection
import com.marcosanz.firmo.feature.f03_legal_info.ui.LibraryItem
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.app_version_label
import com.marcosanz.firmo.resources.legal_about_section
import com.marcosanz.firmo.resources.legal_about_summary
import com.marcosanz.firmo.resources.legal_app_display_name
import com.marcosanz.firmo.resources.legal_info_back_description
import com.marcosanz.firmo.resources.legal_info_title
import com.marcosanz.firmo.resources.legal_libraries_section
import com.marcosanz.firmo.resources.legal_notice_section
import com.marcosanz.firmo.resources.legal_notice_summary
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.components.FirmoTag
import com.marcosanz.firmo.ui.preview.FormFactorPreviews
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Wires [LegalInfoViewModel] to the UI: state → [LegalInfoScreen], events → navigation. */
@Composable
fun LegalInfoScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (LegalTab) -> Unit,
    viewModel: LegalInfoViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Opens links in the browser on Android, iOS and desktop.
    val uriHandler = LocalUriHandler.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            LegalInfoEvent.NavigateBack -> onNavigateBack()
            is LegalInfoEvent.NavigateToDetail -> onNavigateToDetail(event.tab)
            // Ignored when no app can open links (e.g. no browser installed).
            is LegalInfoEvent.OpenUrl -> runCatching { uriHandler.openUri(event.url) }
        }
    }

    LegalInfoScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Stateless "Legal information": about the app and legal notice (each opens its detail tab) and
 * the used libraries. One column in portrait; in wide landscape the libraries move to a second
 * column.
 */
@Composable
fun LegalInfoScreen(
    state: LegalInfoState,
    onAction: (LegalInfoAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AdaptiveBoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            val expanded = this.expanded
            val pageMargin = if (expanded) spacing.xl else spacing.pageMargin
            Column(modifier = Modifier.fillMaxSize()) {
                FirmoHeader(
                    title = stringResource(Res.string.legal_info_title),
                    onBack = { onAction(LegalInfoAction.OnBackClick) },
                    backDescription = stringResource(Res.string.legal_info_back_description),
                    horizontalPadding = pageMargin,
                )
                val scrollModifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(pageMargin)
                if (expanded) {
                    Row(
                        modifier = scrollModifier,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xl, Alignment.CenterHorizontally),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).widthIn(max = 512.dp),
                            verticalArrangement = Arrangement.spacedBy(spacing.lg),
                        ) {
                            AboutSection(state, onAction)
                            NoticeSection(onAction)
                        }
                        LibrariesSection(state, onAction, modifier = Modifier.weight(1f).widthIn(max = 512.dp))
                    }
                } else {
                    Column(
                        modifier = scrollModifier,
                        verticalArrangement = Arrangement.spacedBy(spacing.lg),
                    ) {
                        AboutSection(state, onAction)
                        NoticeSection(onAction)
                        LibrariesSection(state, onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutSection(state: LegalInfoState, onAction: (LegalInfoAction) -> Unit) {
    LegalSection(title = stringResource(Res.string.legal_about_section)) {
        LegalCard(onClick = { onAction(LegalInfoAction.OnAboutClick) }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.sm),
            ) {
                Text(
                    text = stringResource(Res.string.legal_app_display_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                FirmoTag(text = stringResource(Res.string.app_version_label, state.versionName))
            }
            Text(
                text = stringResource(Res.string.legal_about_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NoticeSection(onAction: (LegalInfoAction) -> Unit) {
    LegalSection(title = stringResource(Res.string.legal_notice_section)) {
        LegalCard(onClick = { onAction(LegalInfoAction.OnNoticeClick) }) {
            Text(
                text = stringResource(Res.string.legal_notice_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LibrariesSection(
    state: LegalInfoState,
    onAction: (LegalInfoAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LegalSection(title = stringResource(Res.string.legal_libraries_section), modifier = modifier) {
        state.libraries.forEach { library ->
            LibraryItem(
                library = library,
                onClick = { onAction(LegalInfoAction.OnLibraryClick(library.library)) },
            )
        }
    }
}

private val PreviewState = LegalInfoState(versionName = "1.0.0", libraries = LegalPreviewData.libraries)

@Preview
@Composable
private fun LegalInfoScreenLightPreview() {
    FirmoTheme(darkTheme = false) {
        LegalInfoScreen(state = PreviewState, onAction = {})
    }
}

@Preview
@Composable
private fun LegalInfoScreenDarkPreview() {
    FirmoTheme(darkTheme = true) {
        LegalInfoScreen(state = PreviewState, onAction = {})
    }
}

@FormFactorPreviews
@Composable
private fun LegalInfoScreenFormFactorsPreview() {
    FirmoTheme {
        LegalInfoScreen(state = PreviewState, onAction = {})
    }
}
