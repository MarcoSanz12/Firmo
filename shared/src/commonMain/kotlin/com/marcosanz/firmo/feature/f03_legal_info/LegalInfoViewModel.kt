package com.marcosanz.firmo.feature.f03_legal_info

import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.GetAppVersionUseCase
import com.marcosanz.firmo.domain.usecase.GetUsedLibrariesUseCase

/**
 * "Legal information": app version and used libraries; turns card taps into navigation and
 * library taps into opening their website.
 */
class LegalInfoViewModel(
    getAppVersion: GetAppVersionUseCase,
    getUsedLibraries: GetUsedLibrariesUseCase,
) : MviViewModel<LegalInfoState, LegalInfoAction, LegalInfoEvent>(
    initialState = LegalInfoState(
        versionName = getAppVersion(),
        libraries = getUsedLibraries(),
    ),
) {

    override fun onAction(action: LegalInfoAction) {
        when (action) {
            LegalInfoAction.OnBackClick -> sendEvent(LegalInfoEvent.NavigateBack)
            LegalInfoAction.OnAboutClick -> sendEvent(LegalInfoEvent.NavigateToDetail(LegalTab.About))
            LegalInfoAction.OnNoticeClick -> sendEvent(LegalInfoEvent.NavigateToDetail(LegalTab.Notice))
            is LegalInfoAction.OnLibraryClick -> sendEvent(LegalInfoEvent.OpenUrl(action.library.url))
        }
    }
}
