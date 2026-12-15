package com.marcosanz.firmo.feature.f02_my_signatures

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.DeleteSignatureUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.ToggleFavoriteSignatureUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * "My signatures" ViewModel. The list comes from a database flow, so favorite/delete changes
 * are reflected (and re-sorted) automatically without manual state edits.
 */
class MySignaturesViewModel(
    observeSignatures: ObserveSignaturesUseCase,
    private val toggleFavoriteSignature: ToggleFavoriteSignatureUseCase,
    private val deleteSignature: DeleteSignatureUseCase,
) : MviViewModel<MySignaturesState, MySignaturesAction, MySignaturesEvent>(MySignaturesState()) {

    init {
        observeSignatures()
            .onEach { signatures ->
                updateState {
                    copy(
                        signatures = signatures,
                        isLoading = false,
                        // Drop the dialog if the signature disappeared meanwhile.
                        pendingDeletion = pendingDeletion?.let { pending ->
                            signatures.firstOrNull { it.id == pending.id }
                        },
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onAction(action: MySignaturesAction) {
        when (action) {
            is MySignaturesAction.OnSignatureClick -> {
                val signature = findSignature(action.signatureId) ?: return
                viewModelScope.launch { toggleFavoriteSignature(signature) }
            }

            is MySignaturesAction.OnDeleteClick -> {
                val signature = findSignature(action.signatureId) ?: return
                updateState { copy(pendingDeletion = signature) }
            }

            MySignaturesAction.OnConfirmDelete -> {
                val signature = state.value.pendingDeletion ?: return
                updateState { copy(pendingDeletion = null) }
                viewModelScope.launch { deleteSignature(signature.id) }
            }

            MySignaturesAction.OnDismissDelete -> updateState { copy(pendingDeletion = null) }
            MySignaturesAction.OnNewSignatureClick -> sendEvent(MySignaturesEvent.NavigateToDrawSignature)
            MySignaturesAction.OnBackClick -> sendEvent(MySignaturesEvent.NavigateBack)
        }
    }

    private fun findSignature(id: Long) = state.value.signatures.firstOrNull { it.id == id }
}
