package com.marcosanz.firmo.feature.drawsignature

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.GetSignatureUseCase
import com.marcosanz.firmo.domain.usecase.SaveSignatureUseCase
import kotlinx.coroutines.launch

/**
 * Drawing pad ViewModel: holds the strokes being drawn and saves them through
 * [SaveSignatureUseCase].
 *
 * @param signatureId signature to edit (its strokes are loaded on start), or `null` to create a
 *   new one.
 */
class DrawSignatureViewModel(
    private val signatureId: Long?,
    private val saveSignature: SaveSignatureUseCase,
    getSignature: GetSignatureUseCase,
) : MviViewModel<DrawSignatureState, DrawSignatureAction, DrawSignatureEvent>(
    DrawSignatureState(isEditing = signatureId != null, isLoading = signatureId != null),
) {

    init {
        if (signatureId != null) {
            viewModelScope.launch {
                val signature = getSignature(signatureId)
                if (signature == null) {
                    // Deleted meanwhile: nothing to edit.
                    sendEvent(DrawSignatureEvent.NavigateBack)
                } else {
                    updateState {
                        copy(
                            strokes = signature.strokes,
                            name = signature.name.orEmpty(),
                            signatureNumber = signature.number,
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }

    override fun onAction(action: DrawSignatureAction) {
        when (action) {
            is DrawSignatureAction.OnInkSelected ->
                updateState { copy(selectedInk = action.ink, isEraserActive = false) }

            is DrawSignatureAction.OnNameChange -> updateState {
                copy(name = action.name.take(SaveSignatureUseCase.MAX_NAME_LENGTH))
            }

            DrawSignatureAction.OnEraserClick -> updateState { copy(isEraserActive = !isEraserActive) }
            DrawSignatureAction.OnClearClick -> updateState { copy(strokes = emptyList()) }
            is DrawSignatureAction.OnStrokeCompleted -> updateState { copy(strokes = strokes + action.stroke) }
            is DrawSignatureAction.OnErase -> updateState {
                val remaining = strokes.erase(action.from, action.to, action.radius)
                if (remaining === strokes) this else copy(strokes = remaining)
            }

            DrawSignatureAction.OnSaveClick -> save()
            DrawSignatureAction.OnCloseClick -> sendEvent(DrawSignatureEvent.NavigateBack)
        }
    }

    private fun save() {
        val current = state.value
        if (!current.canSave) return
        updateState { copy(isSaving = true) }
        viewModelScope.launch {
            val id = saveSignature(current.strokes, name = current.name, signatureId = signatureId)
            updateState { copy(isSaving = false) }
            sendEvent(DrawSignatureEvent.SignatureSaved(id))
        }
    }
}
