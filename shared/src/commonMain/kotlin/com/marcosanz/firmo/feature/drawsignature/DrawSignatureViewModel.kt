package com.marcosanz.firmo.feature.drawsignature

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.usecase.SaveSignatureUseCase
import kotlinx.coroutines.launch

/** "New signature" ViewModel: holds the strokes being drawn and saves them through [SaveSignatureUseCase]. */
class DrawSignatureViewModel(
    private val saveSignature: SaveSignatureUseCase,
) : MviViewModel<DrawSignatureState, DrawSignatureAction, DrawSignatureEvent>(DrawSignatureState()) {

    override fun onAction(action: DrawSignatureAction) {
        when (action) {
            is DrawSignatureAction.OnInkSelected ->
                updateState { copy(selectedInk = action.ink, isEraserActive = false) }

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
            val id = saveSignature(current.strokes)
            updateState { copy(isSaving = false) }
            sendEvent(DrawSignatureEvent.SignatureSaved(id))
        }
    }
}
