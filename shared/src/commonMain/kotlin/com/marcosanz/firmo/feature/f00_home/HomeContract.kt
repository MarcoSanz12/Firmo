package com.marcosanz.firmo.feature.f00_home

/** UI state of the main menu. */
data class HomeState(
    val signatureCount: Int = 0,
    val appVersion: String = "",
)

/** User intents sent from the main menu to [HomeViewModel]. */
sealed interface HomeAction {
    data object OnSignDocumentClick : HomeAction
    data object OnMySignaturesClick : HomeAction
    data object OnLegalInfoClick : HomeAction
}

/** One-off effects emitted by [HomeViewModel] to the main menu. */
sealed interface HomeEvent {
    data object NavigateToSignDocument : HomeEvent
    data object NavigateToMySignatures : HomeEvent
    data object NavigateToLegalInfo : HomeEvent
}
