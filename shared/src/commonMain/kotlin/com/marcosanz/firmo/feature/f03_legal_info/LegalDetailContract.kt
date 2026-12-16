package com.marcosanz.firmo.feature.f03_legal_info

import com.marcosanz.firmo.domain.model.AppDetails

/** UI state of the legal detail screen. */
data class LegalDetailState(
    val selectedTab: LegalTab,
    val details: AppDetails,
)

/** User intents sent from the legal detail screen to [LegalDetailViewModel]. */
sealed interface LegalDetailAction {
    data class OnTabSelect(val tab: LegalTab) : LegalDetailAction
    data object OnBackClick : LegalDetailAction
}

/** One-off effects emitted by [LegalDetailViewModel]. */
sealed interface LegalDetailEvent {
    data object NavigateBack : LegalDetailEvent
}
