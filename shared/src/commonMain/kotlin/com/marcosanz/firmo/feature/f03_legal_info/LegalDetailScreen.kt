package com.marcosanz.firmo.feature.f03_legal_info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.domain.model.AppDetails
import com.marcosanz.firmo.feature.f03_legal_info.ui.LegalCard
import com.marcosanz.firmo.feature.f03_legal_info.ui.LegalSection
import com.marcosanz.firmo.feature.f03_legal_info.ui.TechDetail
import com.marcosanz.firmo.feature.f03_legal_info.ui.TechDetailsCard
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.app_version_label
import com.marcosanz.firmo.resources.legal_about_section
import com.marcosanz.firmo.resources.legal_app_display_name
import com.marcosanz.firmo.resources.legal_app_tagline
import com.marcosanz.firmo.resources.legal_detail_back_description
import com.marcosanz.firmo.resources.legal_license_body
import com.marcosanz.firmo.resources.legal_license_title
import com.marcosanz.firmo.resources.legal_notice_10_body
import com.marcosanz.firmo.resources.legal_notice_10_title
import com.marcosanz.firmo.resources.legal_notice_1_body
import com.marcosanz.firmo.resources.legal_notice_1_title
import com.marcosanz.firmo.resources.legal_notice_2_body
import com.marcosanz.firmo.resources.legal_notice_2_title
import com.marcosanz.firmo.resources.legal_notice_3_body
import com.marcosanz.firmo.resources.legal_notice_3_title
import com.marcosanz.firmo.resources.legal_notice_4_body
import com.marcosanz.firmo.resources.legal_notice_4_title
import com.marcosanz.firmo.resources.legal_notice_5_body
import com.marcosanz.firmo.resources.legal_notice_5_title
import com.marcosanz.firmo.resources.legal_notice_6_body
import com.marcosanz.firmo.resources.legal_notice_6_title
import com.marcosanz.firmo.resources.legal_notice_7_body
import com.marcosanz.firmo.resources.legal_notice_7_title
import com.marcosanz.firmo.resources.legal_notice_8_body
import com.marcosanz.firmo.resources.legal_notice_8_title
import com.marcosanz.firmo.resources.legal_notice_9_body
import com.marcosanz.firmo.resources.legal_notice_9_title
import com.marcosanz.firmo.resources.legal_notice_intro
import com.marcosanz.firmo.resources.legal_notice_last_update
import com.marcosanz.firmo.resources.legal_notice_section
import com.marcosanz.firmo.resources.legal_purpose_body_1
import com.marcosanz.firmo.resources.legal_purpose_body_2
import com.marcosanz.firmo.resources.legal_purpose_title
import com.marcosanz.firmo.resources.legal_tab_about
import com.marcosanz.firmo.resources.legal_tab_notice
import com.marcosanz.firmo.resources.legal_tabs_description
import com.marcosanz.firmo.resources.legal_tech_compatibility
import com.marcosanz.firmo.resources.legal_tech_last_update
import com.marcosanz.firmo.resources.legal_tech_running_on
import com.marcosanz.firmo.resources.legal_tech_storage
import com.marcosanz.firmo.resources.legal_tech_storage_value
import com.marcosanz.firmo.resources.legal_tech_title
import com.marcosanz.firmo.resources.legal_tech_version
import com.marcosanz.firmo.resources.legal_tech_version_value
import com.marcosanz.firmo.core.format.rememberLocalizedFormatter
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.components.FirmoSegmentedControl
import com.marcosanz.firmo.ui.components.FirmoTag
import com.marcosanz.firmo.ui.preview.FormFactorPreviews
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Wires [LegalDetailViewModel] (opened on [initialTab]) to the UI. */
@Composable
fun LegalDetailScreenRoot(
    initialTab: LegalTab,
    onNavigateBack: () -> Unit,
    viewModel: LegalDetailViewModel = koinViewModel { parametersOf(initialTab) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            LegalDetailEvent.NavigateBack -> onNavigateBack()
        }
    }

    LegalDetailScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Stateless legal detail with two tabs: "About the app" (purpose and technical details) and the
 * legal notice. In wide landscape the tabs sit next to the title and the content uses two columns.
 */
@Composable
fun LegalDetailScreen(
    state: LegalDetailState,
    onAction: (LegalDetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AdaptiveBoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            val expanded = this.expanded
            val pageMargin = if (expanded) spacing.xl else spacing.pageMargin
            val tabs: @Composable (Modifier) -> Unit = { tabsModifier ->
                FirmoSegmentedControl(
                    options = listOf(
                        stringResource(Res.string.legal_tab_about),
                        stringResource(Res.string.legal_tab_notice),
                    ),
                    selectedIndex = state.selectedTab.ordinal,
                    onSelect = { onAction(LegalDetailAction.OnTabSelect(LegalTab.entries[it])) },
                    description = stringResource(Res.string.legal_tabs_description),
                    modifier = tabsModifier,
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                FirmoHeader(
                    title = stringResource(
                        when (state.selectedTab) {
                            LegalTab.About -> Res.string.legal_about_section
                            LegalTab.Notice -> Res.string.legal_notice_section
                        },
                    ),
                    onBack = { onAction(LegalDetailAction.OnBackClick) },
                    backDescription = stringResource(Res.string.legal_detail_back_description),
                    horizontalPadding = pageMargin,
                ) {
                    if (expanded) tabs(Modifier.width(320.dp))
                }
                if (!expanded) {
                    tabs(Modifier.fillMaxWidth().padding(horizontal = pageMargin, vertical = spacing.sm))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                val contentModifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(pageMargin)
                when (state.selectedTab) {
                    LegalTab.About -> AboutTab(state.details, expanded, contentModifier)
                    LegalTab.Notice -> NoticeTab(expanded, contentModifier)
                }
            }
        }
    }
}

@Composable
private fun AboutTab(details: AppDetails, expanded: Boolean, modifier: Modifier) {
    val spacing = FirmoTheme.spacing
    if (expanded) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(spacing.xl, Alignment.CenterHorizontally),
        ) {
            Column(
                modifier = Modifier.weight(1f).widthIn(max = 512.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                AppIdentityCard(details)
                PurposeSection()
                LicenseSection()
            }
            TechDetailsSection(details, Modifier.weight(1f).widthIn(max = 512.dp))
        }
    } else {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
            AppIdentityCard(details)
            PurposeSection()
            LicenseSection()
            TechDetailsSection(details)
        }
    }
}

@Composable
private fun AppIdentityCard(details: AppDetails) {
    LegalCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.md),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.xs),
            ) {
                Text(
                    text = stringResource(Res.string.legal_app_display_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(Res.string.legal_app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FirmoTag(text = stringResource(Res.string.app_version_label, details.versionName))
        }
    }
}

@Composable
private fun PurposeSection() {
    LegalSection(title = stringResource(Res.string.legal_purpose_title)) {
        val appName = stringResource(Res.string.legal_app_display_name)
        listOf(
            stringResource(Res.string.legal_purpose_body_1, appName),
            stringResource(Res.string.legal_purpose_body_2),
        ).forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** States that the app is open-source software under the MIT License (see LICENSE at the repo root). */
@Composable
private fun LicenseSection() {
    LegalSection(title = stringResource(Res.string.legal_license_title)) {
        Text(
            text = stringResource(Res.string.legal_license_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TechDetailsSection(details: AppDetails, modifier: Modifier = Modifier) {
    // "December 2026", "diciembre de 2026", "2026年12月"… capitalized for languages that write
    // month names in lowercase ("Diciembre de 2026").
    val lastUpdate = rememberLocalizedFormatter()
        .monthYear(details.buildYear, details.buildMonth)
        .replaceFirstChar { it.titlecase() }
    LegalSection(title = stringResource(Res.string.legal_tech_title), modifier = modifier) {
        TechDetailsCard(
            rows = listOf(
                TechDetail(
                    label = stringResource(Res.string.legal_tech_version),
                    value = stringResource(Res.string.legal_tech_version_value, details.versionName, details.versionCode),
                ),
                TechDetail(stringResource(Res.string.legal_tech_running_on), details.runningOn),
                TechDetail(stringResource(Res.string.legal_tech_compatibility), details.minimumSystem),
                TechDetail(
                    label = stringResource(Res.string.legal_tech_storage),
                    value = stringResource(Res.string.legal_tech_storage_value),
                ),
                TechDetail(
                    label = stringResource(Res.string.legal_tech_last_update),
                    value = lastUpdate,
                ),
            ),
        )
    }
}

/** Sections of the privacy policy, in order: title and body. */
private val NoticeSections: List<Pair<StringResource, StringResource>> = listOf(
    Res.string.legal_notice_1_title to Res.string.legal_notice_1_body,
    Res.string.legal_notice_2_title to Res.string.legal_notice_2_body,
    Res.string.legal_notice_3_title to Res.string.legal_notice_3_body,
    Res.string.legal_notice_4_title to Res.string.legal_notice_4_body,
    Res.string.legal_notice_5_title to Res.string.legal_notice_5_body,
    Res.string.legal_notice_6_title to Res.string.legal_notice_6_body,
    Res.string.legal_notice_7_title to Res.string.legal_notice_7_body,
    Res.string.legal_notice_8_title to Res.string.legal_notice_8_body,
    Res.string.legal_notice_9_title to Res.string.legal_notice_9_body,
    Res.string.legal_notice_10_title to Res.string.legal_notice_10_body,
)

/** Date of the current privacy policy text; update it together with the legal_notice_* strings. */
private const val PolicyYear = 2026
private const val PolicyMonth = 12
private const val PolicyDay = 18

@Composable
private fun NoticeTab(expanded: Boolean, modifier: Modifier) {
    val spacing = FirmoTheme.spacing
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
        NoticeIntro(Modifier.fillMaxWidth())
        if (expanded) {
            val half = (NoticeSections.size + 1) / 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xl, Alignment.CenterHorizontally),
            ) {
                NoticeColumn(NoticeSections.take(half), Modifier.weight(1f).widthIn(max = 512.dp))
                NoticeColumn(NoticeSections.drop(half), Modifier.weight(1f).widthIn(max = 512.dp))
            }
        } else {
            NoticeColumn(NoticeSections)
        }
    }
}

/** Last-updated date and introductory paragraph of the privacy policy. */
@Composable
private fun NoticeIntro(modifier: Modifier = Modifier) {
    val date = rememberLocalizedFormatter().mediumDate(PolicyYear, PolicyMonth, PolicyDay)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.sm)) {
        Text(
            text = stringResource(Res.string.legal_notice_last_update, date),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.legal_notice_intro, stringResource(Res.string.legal_app_display_name)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Notice sections separated by hairlines. */
@Composable
private fun NoticeColumn(sections: List<Pair<StringResource, StringResource>>, modifier: Modifier = Modifier) {
    val spacing = FirmoTheme.spacing
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        sections.forEachIndexed { index, (title, body) ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val PreviewDetails = AppDetails(
    versionName = "1.0.0",
    versionCode = "1",
    buildYear = 2026,
    buildMonth = 12,
    runningOn = "Android 16 (API 36)",
    minimumSystem = "Android 8.0+",
)

@Preview
@Composable
private fun LegalDetailAboutPreview() {
    FirmoTheme(darkTheme = false) {
        LegalDetailScreen(state = LegalDetailState(LegalTab.About, PreviewDetails), onAction = {})
    }
}

@Preview
@Composable
private fun LegalDetailNoticeDarkPreview() {
    FirmoTheme(darkTheme = true) {
        LegalDetailScreen(state = LegalDetailState(LegalTab.Notice, PreviewDetails), onAction = {})
    }
}

@FormFactorPreviews
@Composable
private fun LegalDetailFormFactorsPreview() {
    FirmoTheme {
        LegalDetailScreen(state = LegalDetailState(LegalTab.About, PreviewDetails), onAction = {})
    }
}
