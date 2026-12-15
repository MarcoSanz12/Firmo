package com.marcosanz.firmo.feature.drawsignature

import com.marcosanz.firmo.data.repository.InMemorySignatureRepository
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.usecase.SaveSignatureUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DrawSignatureViewModelTest {

    private val repository = InMemorySignatureRepository()

    private fun createViewModel() = DrawSignatureViewModel(
        SaveSignatureUseCase(repository) { 1_000L },
    )

    private fun horizontalStroke(y: Float) = SignatureStroke(
        points = listOf(SignaturePoint(0.1f, y), SignaturePoint(0.9f, y)),
        ink = SignatureInk.Default,
        widthFraction = 0.01f,
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cannotSaveWithoutStrokes() {
        val viewModel = createViewModel()

        assertFalse(viewModel.state.value.canSave)
    }

    @Test
    fun selectingAnInkLeavesEraserMode() {
        val viewModel = createViewModel()

        viewModel.onAction(DrawSignatureAction.OnEraserClick)
        assertTrue(viewModel.state.value.isEraserActive)

        viewModel.onAction(DrawSignatureAction.OnInkSelected(SignatureInk.Red))
        assertFalse(viewModel.state.value.isEraserActive)
        assertEquals(SignatureInk.Red, viewModel.state.value.selectedInk)
    }

    @Test
    fun eraserCutsOnlyTheTouchedPartOfTheTouchedStroke() {
        val viewModel = createViewModel()
        val top = horizontalStroke(0.1f)
        val bottom = horizontalStroke(0.3f)
        viewModel.onAction(DrawSignatureAction.OnStrokeCompleted(top))
        viewModel.onAction(DrawSignatureAction.OnStrokeCompleted(bottom))

        // Touches the middle of the top segment, between its two points.
        val touch = SignaturePoint(0.5f, 0.11f)
        viewModel.onAction(DrawSignatureAction.OnErase(touch, touch, radius = 0.02f))

        val strokes = viewModel.state.value.strokes
        assertEquals(3, strokes.size, "top stroke split in two, bottom untouched")
        assertEquals(bottom, strokes.last())
        assertTrue(strokes[0].points.all { it.x < 0.5f } && strokes[1].points.all { it.x > 0.5f })
    }

    @Test
    fun clearRemovesEverything() {
        val viewModel = createViewModel()
        viewModel.onAction(DrawSignatureAction.OnStrokeCompleted(horizontalStroke(0.1f)))

        viewModel.onAction(DrawSignatureAction.OnClearClick)

        assertTrue(viewModel.state.value.strokes.isEmpty())
    }

    @Test
    fun saveStoresTheSignatureAndEmitsSaved() = runTest {
        val viewModel = createViewModel()
        val stroke = horizontalStroke(0.2f)
        viewModel.onAction(DrawSignatureAction.OnStrokeCompleted(stroke))

        viewModel.onAction(DrawSignatureAction.OnSaveClick)

        val event = viewModel.events.first()
        assertTrue(event is DrawSignatureEvent.SignatureSaved)
        val saved = repository.observeSignatures().first().single()
        assertEquals(event.signatureId, saved.id)
        assertEquals(listOf(stroke), saved.strokes)
        assertEquals(1_000L, saved.createdAtMillis)
    }
}
