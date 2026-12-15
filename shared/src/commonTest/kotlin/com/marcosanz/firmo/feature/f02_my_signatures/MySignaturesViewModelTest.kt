package com.marcosanz.firmo.feature.f02_my_signatures

import com.marcosanz.firmo.data.repository.InMemorySignatureRepository
import com.marcosanz.firmo.domain.usecase.DeleteSignatureUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.SetSignaturesFavoriteUseCase
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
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
class MySignaturesViewModelTest {

    // Preview data: 1 = favorite (used today), 2 = used 4 days ago, 3 = never used (created 12 days ago).
    private val repository = InMemorySignatureRepository(SignaturePreviewData.signatures)

    private fun createViewModel(repo: InMemorySignatureRepository = repository) = MySignaturesViewModel(
        observeSignatures = ObserveSignaturesUseCase(repo),
        setSignaturesFavorite = SetSignaturesFavoriteUseCase(repo),
        deleteSignatures = DeleteSignatureUseCase(repo),
    )

    private val MySignaturesViewModel.ids get() = state.value.signatures.map { it.id }
    private val MySignaturesViewModel.favoriteIds
        get() = state.value.signatures.filter { it.isFavorite }.map { it.id }.toSet()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun listIsLoadedInDisplayOrder() {
        val viewModel = createViewModel()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(listOf(1L, 2L, 3L), viewModel.ids)
    }

    @Test
    fun clickingASignatureOpensTheEditor() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnSignatureClick(3))

        assertEquals(MySignaturesEvent.NavigateToEditSignature(3), viewModel.events.first())
        assertEquals(setOf(1L), viewModel.favoriteIds, "favorites are untouched")
    }

    @Test
    fun longClickStartsSelectionAndClicksToggleIt() {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnSignatureLongClick(2))
        assertTrue(viewModel.state.value.isSelectionMode)

        viewModel.onAction(MySignaturesAction.OnSignatureClick(3))
        assertEquals(setOf(2L, 3L), viewModel.state.value.selectedIds)

        viewModel.onAction(MySignaturesAction.OnSignatureClick(2))
        viewModel.onAction(MySignaturesAction.OnSignatureClick(3))
        assertFalse(viewModel.state.value.isSelectionMode)
    }

    @Test
    fun clearSelectionLeavesSelectionMode() {
        val viewModel = createViewModel()
        viewModel.onAction(MySignaturesAction.OnSignatureLongClick(2))

        viewModel.onAction(MySignaturesAction.OnClearSelection)

        assertFalse(viewModel.state.value.isSelectionMode)
    }

    @Test
    fun favoriteSelectedMarksAllWhenSomeAreNotFavorites() {
        val viewModel = createViewModel()
        viewModel.onAction(MySignaturesAction.OnSignatureLongClick(1))
        viewModel.onAction(MySignaturesAction.OnSignatureClick(3))

        viewModel.onAction(MySignaturesAction.OnFavoriteSelectedClick)

        assertEquals(setOf(1L, 3L), viewModel.favoriteIds)
        assertEquals(listOf(1L, 3L, 2L), viewModel.ids, "favorites first, then by recency")
        assertFalse(viewModel.state.value.isSelectionMode)
    }

    @Test
    fun favoriteSelectedUnmarksAllWhenAllAreFavorites() {
        val viewModel = createViewModel()
        viewModel.onAction(MySignaturesAction.OnSignatureLongClick(1))

        viewModel.onAction(MySignaturesAction.OnFavoriteSelectedClick)

        assertTrue(viewModel.favoriteIds.isEmpty())
    }

    @Test
    fun deleteAsksForConfirmationFirst() {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnDeleteClick(2))
        assertEquals(setOf(2L), viewModel.state.value.pendingDeletionIds)
        assertEquals(3, viewModel.state.value.signatures.size)

        viewModel.onAction(MySignaturesAction.OnConfirmDelete)
        assertTrue(viewModel.state.value.pendingDeletionIds.isEmpty())
        assertEquals(listOf(1L, 3L), viewModel.ids)
    }

    @Test
    fun deleteSelectedRemovesEverySelectedSignatureAfterConfirmation() {
        val viewModel = createViewModel()
        viewModel.onAction(MySignaturesAction.OnSignatureLongClick(1))
        viewModel.onAction(MySignaturesAction.OnSignatureClick(3))

        viewModel.onAction(MySignaturesAction.OnDeleteSelectedClick)
        assertEquals(setOf(1L, 3L), viewModel.state.value.pendingDeletionIds)

        viewModel.onAction(MySignaturesAction.OnConfirmDelete)
        assertEquals(listOf(2L), viewModel.ids)
        assertFalse(viewModel.state.value.isSelectionMode)
    }

    @Test
    fun dismissingTheDialogKeepsTheSignaturesAndTheSelection() {
        val viewModel = createViewModel()
        viewModel.onAction(MySignaturesAction.OnSignatureLongClick(2))

        viewModel.onAction(MySignaturesAction.OnDeleteSelectedClick)
        viewModel.onAction(MySignaturesAction.OnDismissDelete)

        assertTrue(viewModel.state.value.pendingDeletionIds.isEmpty())
        assertEquals(setOf(2L), viewModel.state.value.selectedIds)
        assertEquals(3, viewModel.state.value.signatures.size)
    }

    @Test
    fun emptyRepositoryShowsEmptyState() {
        val viewModel = createViewModel(InMemorySignatureRepository())

        assertTrue(viewModel.state.value.isEmpty)
    }

    @Test
    fun newSignatureClickNavigatesToDrawing() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnNewSignatureClick)

        assertEquals(MySignaturesEvent.NavigateToDrawSignature, viewModel.events.first())
    }

    @Test
    fun backClickNavigatesBack() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnBackClick)

        assertEquals(MySignaturesEvent.NavigateBack, viewModel.events.first())
    }
}
