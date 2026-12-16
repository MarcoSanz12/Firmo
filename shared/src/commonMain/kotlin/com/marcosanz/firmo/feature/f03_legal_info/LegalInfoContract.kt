package com.marcosanz.firmo.feature.f03_legal_info

import com.marcosanz.firmo.domain.model.OpenSourceLibrary
import com.marcosanz.firmo.domain.model.UsedLibrary
import kotlinx.serialization.Serializable

/** Tabs of the legal detail screen. */
@Serializable
enum class LegalTab { About, Notice }

/** UI state of "Legal information". */
data class LegalInfoState(
    val versionName: String = "",
    val libraries: List<UsedLibrary> = emptyList(),
)

/** User intents sent from "Legal information" to [LegalInfoViewModel]. */
sealed interface LegalInfoAction {
    data object OnBackClick : LegalInfoAction
    data object OnAboutClick : LegalInfoAction
    data object OnNoticeClick : LegalInfoAction
    data class OnLibraryClick(val library: OpenSourceLibrary) : LegalInfoAction
}

/** One-off effects emitted by [LegalInfoViewModel]. */
sealed interface LegalInfoEvent {
    data object NavigateBack : LegalInfoEvent
    data class NavigateToDetail(val tab: LegalTab) : LegalInfoEvent

    /** Opens [url] outside the app (browser). */
    data class OpenUrl(val url: String) : LegalInfoEvent
}
