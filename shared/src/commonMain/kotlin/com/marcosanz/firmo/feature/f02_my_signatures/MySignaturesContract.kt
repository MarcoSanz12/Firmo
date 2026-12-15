package com.marcosanz.firmo.feature.f02_my_signatures

import com.marcosanz.firmo.domain.model.Signature

/**
 * "My signatures" UI state.
 *
 * @param signatures saved signatures, already in display order (favorites first, then most recent).
 * @param isLoading `true` until the first database emission arrives.
 * @param selectedIds signatures selected for a bulk action; selection mode is on while not empty.
 * @param pendingDeletionIds signatures waiting for delete confirmation; the dialog is shown while
 *   not empty.
 */
data class MySignaturesState(
    val signatures: List<Signature> = emptyList(),
    val isLoading: Boolean = true,
    val selectedIds: Set<Long> = emptySet(),
    val pendingDeletionIds: Set<Long> = emptySet(),
) {
    /** `true` when loading finished and there is nothing to show. */
    val isEmpty: Boolean get() = !isLoading && signatures.isEmpty()

    /** In selection mode taps toggle the selection instead of opening the editor. */
    val isSelectionMode: Boolean get() = selectedIds.isNotEmpty()

    val selectedSignatures: List<Signature> get() = signatures.filter { it.id in selectedIds }
    val selectedSignaturesAreAllFavorite: Boolean get() = selectedSignatures.all { it.isFavorite }
}

/** User intents of the "My signatures" screen. */
sealed interface MySignaturesAction {
    /** Opens the editor, or toggles the selection while in selection mode. */
    data class OnSignatureClick(val signatureId: Long) : MySignaturesAction

    /** Enters selection mode with the signature selected, or toggles it if already in that mode. */
    data class OnSignatureLongClick(val signatureId: Long) : MySignaturesAction
    data object OnClearSelection : MySignaturesAction

    /** Marks every selected signature as favorite, or un-marks them if all already were. */
    data object OnFavoriteSelectedClick : MySignaturesAction
    data object OnDeleteSelectedClick : MySignaturesAction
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
    data class NavigateToEditSignature(val signatureId: Long) : MySignaturesEvent
}
