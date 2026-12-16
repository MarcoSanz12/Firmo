package com.marcosanz.firmo.feature.f03_legal_info

import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.GetAppDetailsUseCase

/**
 * Legal detail: "About the app" (technical details) and the legal notice, as two tabs.
 *
 * @param initialTab tab opened from "Legal information"; the selection then lives here, so it
 *   survives configuration changes.
 */
class LegalDetailViewModel(
    initialTab: LegalTab,
    getAppDetails: GetAppDetailsUseCase,
) : MviViewModel<LegalDetailState, LegalDetailAction, LegalDetailEvent>(
    initialState = LegalDetailState(selectedTab = initialTab, details = getAppDetails()),
) {

    override fun onAction(action: LegalDetailAction) {
        when (action) {
            is LegalDetailAction.OnTabSelect -> updateState { copy(selectedTab = action.tab) }
            LegalDetailAction.OnBackClick -> sendEvent(LegalDetailEvent.NavigateBack)
        }
    }
}
