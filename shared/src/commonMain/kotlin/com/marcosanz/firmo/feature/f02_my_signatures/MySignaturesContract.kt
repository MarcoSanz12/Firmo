package com.marcosanz.firmo.feature.f02_my_signatures

import com.marcosanz.firmo.domain.model.Signature

/**
 * "My signatures" UI state.
 *
 * @param signatures saved signatures, already in display order (favorite first, then most recent).
 * @param isLoading `true` until the first database emission arrives.
 * @param pendingDeletion signature waiting for delete confirmation, or `null` when no dialog is shown.
 */
data class MySignaturesState(
    val signatures: List<Signature> = emptyList(),
    val isLoading: Boolean = true,
    val pendingDeletion: Signature? = null,
) {
    /** `true` when loading finished and there is nothing to show. */
    val isEmpty: Boolean get() = !isLoading && signatures.isEmpty()
}

/** User intents of the "My signatures" screen. */
sealed interface MySignaturesAction {
    /** Tapping a card toggles it as the favorite signature. */
    data class OnSignatureClick(val signatureId: Long) : MySignaturesAction
    data class OnDeleteClick(val signatureId: Long) : MySignaturesAction
    data object OnConfirmDelete : MySignaturesAction
    data object OnDismissDelete : MySignaturesAction
    data object OnNewSignatureClick : MySignaturesAction
    data object OnBackClick : MySignaturesAction
}

/** One-off effects emitted by [MySignaturesViewModel]. */
sealed interface MySignaturesEvent {
    data object NavigateBack : MySignaturesEvent
    data object NavigateToDrawSignature : MySignaturesEvent
}
