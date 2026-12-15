package com.marcosanz.firmo.feature.f02_my_signatures

import com.marcosanz.firmo.data.repository.InMemorySignatureRepository
import com.marcosanz.firmo.domain.usecase.DeleteSignatureUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.ToggleFavoriteSignatureUseCase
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MySignaturesViewModelTest {

    // Preview data: 1 = favorite (used today), 2 = used 4 days ago, 3 = never used (created 12 days ago).
    private val repository = InMemorySignatureRepository(SignaturePreviewData.signatures)

    private fun createViewModel() = MySignaturesViewModel(
        observeSignatures = ObserveSignaturesUseCase(repository),
        toggleFavoriteSignature = ToggleFavoriteSignatureUseCase(repository),
        deleteSignature = DeleteSignatureUseCase(repository),
    )

    private val MySignaturesViewModel.ids get() = state.value.signatures.map { it.id }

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
    fun clickingASignatureMakesItTheOnlyFavoriteAndMovesItToTheTop() {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnSignatureClick(3))

        assertEquals(listOf(3L, 1L, 2L), viewModel.ids)
        assertEquals(listOf(3L), viewModel.state.value.signatures.filter { it.isFavorite }.map { it.id })
    }

    @Test
    fun clickingTheFavoriteAgainUnmarksIt() {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnSignatureClick(1))

        assertTrue(viewModel.state.value.signatures.none { it.isFavorite })
    }

    @Test
    fun deleteAsksForConfirmationFirst() {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnDeleteClick(2))
        assertEquals(2L, viewModel.state.value.pendingDeletion?.id)
        assertEquals(3, viewModel.state.value.signatures.size)

        viewModel.onAction(MySignaturesAction.OnConfirmDelete)
        assertNull(viewModel.state.value.pendingDeletion)
        assertEquals(listOf(1L, 3L), viewModel.ids)
    }

    @Test
    fun dismissingTheDialogKeepsTheSignature() {
        val viewModel = createViewModel()

        viewModel.onAction(MySignaturesAction.OnDeleteClick(2))
        viewModel.onAction(MySignaturesAction.OnDismissDelete)

        assertNull(viewModel.state.value.pendingDeletion)
        assertEquals(3, viewModel.state.value.signatures.size)
    }

    @Test
    fun emptyRepositoryShowsEmptyState() {
        val viewModel = MySignaturesViewModel(
            observeSignatures = ObserveSignaturesUseCase(InMemorySignatureRepository()),
            toggleFavoriteSignature = ToggleFavoriteSignatureUseCase(repository),
            deleteSignature = DeleteSignatureUseCase(repository),
        )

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
