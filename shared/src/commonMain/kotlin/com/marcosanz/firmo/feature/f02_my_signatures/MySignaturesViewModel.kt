package com.marcosanz.firmo.feature.f02_my_signatures

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.DeleteSignatureUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.SetSignaturesFavoriteUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * "My signatures" ViewModel. The list comes from a database flow, so favorite/delete changes
 * are reflected (and re-sorted) automatically without manual state edits.
 */
class MySignaturesViewModel(
    observeSignatures: ObserveSignaturesUseCase,
    private val setSignaturesFavorite: SetSignaturesFavoriteUseCase,
    private val deleteSignatures: DeleteSignatureUseCase,
) : MviViewModel<MySignaturesState, MySignaturesAction, MySignaturesEvent>(MySignaturesState()) {

    init {
        observeSignatures()
            .onEach { signatures ->
                val existingIds = signatures.mapTo(mutableSetOf()) { it.id }
                updateState {
                    copy(
                        signatures = signatures,
                        isLoading = false,
                        // Forget signatures that disappeared meanwhile.
                        selectedIds = selectedIds intersect existingIds,
                        pendingDeletionIds = pendingDeletionIds intersect existingIds,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onAction(action: MySignaturesAction) {
        when (action) {
            is MySignaturesAction.OnSignatureClick ->
                if (state.value.isSelectionMode) {
                    toggleSelection(action.signatureId)
                } else {
                    sendEvent(MySignaturesEvent.NavigateToEditSignature(action.signatureId))
                }

            is MySignaturesAction.OnSignatureLongClick -> toggleSelection(action.signatureId)
            MySignaturesAction.OnClearSelection -> updateState { copy(selectedIds = emptySet()) }

            MySignaturesAction.OnFavoriteSelectedClick -> {
                val selected = state.value.selectedSignatures
                if (selected.isEmpty()) return
                updateState { copy(selectedIds = emptySet()) }
                viewModelScope.launch { setSignaturesFavorite(selected) }
            }

            MySignaturesAction.OnDeleteSelectedClick -> updateState {
                if (selectedIds.isEmpty()) this else copy(pendingDeletionIds = selectedIds)
            }

            is MySignaturesAction.OnDeleteClick -> {
                if (state.value.signatures.none { it.id == action.signatureId }) return
                updateState { copy(pendingDeletionIds = setOf(action.signatureId)) }
            }

            MySignaturesAction.OnConfirmDelete -> {
                val ids = state.value.pendingDeletionIds
                if (ids.isEmpty()) return
                updateState { copy(pendingDeletionIds = emptySet(), selectedIds = selectedIds - ids) }
                viewModelScope.launch { deleteSignatures(ids) }
            }

            MySignaturesAction.OnDismissDelete -> updateState { copy(pendingDeletionIds = emptySet()) }
            MySignaturesAction.OnNewSignatureClick -> sendEvent(MySignaturesEvent.NavigateToDrawSignature)
            MySignaturesAction.OnBackClick -> sendEvent(MySignaturesEvent.NavigateBack)
        }
    }

    private fun toggleSelection(id: Long) {
        if (state.value.signatures.none { it.id == id }) return
        updateState {
            copy(selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id)
        }
    }
}
