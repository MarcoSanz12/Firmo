package com.marcosanz.firmo.feature.f00_home

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.GetAppVersionUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignatureCountUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/** Main menu ViewModel: exposes the signature count and app version, and turns clicks into navigation events. */
class HomeViewModel(
    observeSignatureCount: ObserveSignatureCountUseCase,
    getAppVersion: GetAppVersionUseCase,
) : MviViewModel<HomeState, HomeAction, HomeEvent>(
    initialState = HomeState(appVersion = getAppVersion()),
) {

    init {
        observeSignatureCount()
            .onEach { count -> updateState { copy(signatureCount = count) } }
            .launchIn(viewModelScope)
    }

    override fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnSignDocumentClick -> sendEvent(HomeEvent.NavigateToSignDocument)
            HomeAction.OnMySignaturesClick -> sendEvent(HomeEvent.NavigateToMySignatures)
            HomeAction.OnLegalInfoClick -> sendEvent(HomeEvent.NavigateToLegalInfo)
        }
    }
}
