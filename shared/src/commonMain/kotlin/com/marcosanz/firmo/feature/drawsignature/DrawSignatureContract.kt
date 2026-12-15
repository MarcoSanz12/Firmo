package com.marcosanz.firmo.feature.drawsignature

import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke

/**
 * Drawing pad UI state, shared by "New signature" and "Edit signature".
 *
 * @param strokes finished strokes, in drawing order.
 * @param isEraserActive when `true`, touches erase whole strokes instead of drawing.
 * @param isSaving `true` while the signature is being written to the database.
 * @param isEditing `true` when an existing signature is being edited instead of created.
 * @param isLoading `true` while the strokes of the edited signature are being loaded.
 * @param name name typed in the header; empty means "use the default name".
 * @param signatureNumber sequential number of the edited signature (for the default
 *   "Signature N" placeholder), or `null` for a new one.
 */
data class DrawSignatureState(
    val strokes: List<SignatureStroke> = emptyList(),
    val name: String = "",
    val signatureNumber: Int? = null,
    val selectedInk: SignatureInk = SignatureInk.Default,
    val isEraserActive: Boolean = false,
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
) {
    val canSave: Boolean get() = strokes.isNotEmpty() && !isSaving && !isLoading
}

/** User intents of the "New signature" screen. */
sealed interface DrawSignatureAction {
    /** Selecting an ink also leaves eraser mode. */
    data class OnInkSelected(val ink: SignatureInk) : DrawSignatureAction
    data class OnNameChange(val name: String) : DrawSignatureAction
    data object OnEraserClick : DrawSignatureAction
    data object OnClearClick : DrawSignatureAction
    data class OnStrokeCompleted(val stroke: SignatureStroke) : DrawSignatureAction

    /**
     * Eraser moved from [from] to [to] (equal on the first touch). Only the stroke parts within
     * [radius] of that path are removed. Values are normalized by the pad width.
     */
    data class OnErase(
        val from: SignaturePoint,
        val to: SignaturePoint,
        val radius: Float,
    ) : DrawSignatureAction
    data object OnSaveClick : DrawSignatureAction
    data object OnCloseClick : DrawSignatureAction
}

/** One-off effects emitted by [DrawSignatureViewModel]. */
sealed interface DrawSignatureEvent {
    data object NavigateBack : DrawSignatureEvent
    data class SignatureSaved(val signatureId: Long) : DrawSignatureEvent
}
