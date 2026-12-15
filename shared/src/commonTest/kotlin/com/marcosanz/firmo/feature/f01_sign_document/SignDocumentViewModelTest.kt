package com.marcosanz.firmo.feature.f01_sign_document

import androidx.compose.ui.graphics.ImageBitmap
import com.marcosanz.firmo.core.pdf.A4PageInfo
import com.marcosanz.firmo.core.pdf.PdfDocument
import com.marcosanz.firmo.core.pdf.PdfEngine
import com.marcosanz.firmo.core.pdf.PdfSignatureWriter
import com.marcosanz.firmo.data.repository.InMemorySignatureRepository
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.marcosanz.firmo.domain.pdf.PdfPath
import com.marcosanz.firmo.domain.usecase.MarkSignaturesUsedUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.SignPdfUseCase
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SignDocumentViewModelTest {

    private val repository = InMemorySignatureRepository(SignaturePreviewData.signatures)
    private val writer = RecordingWriter()
    private val documentBytes = byteArrayOf(1, 2, 3)

    private fun createViewModel(engine: PdfEngine = FakePdfEngine(pageCount = 3)) = SignDocumentViewModel(
        observeSignatures = ObserveSignaturesUseCase(repository),
        pdfEngine = engine,
        signPdf = SignPdfUseCase(writer),
        markSignaturesUsed = MarkSignaturesUsedUseCase(repository) { NOW },
    )

    private fun SignDocumentViewModel.openDocument(name: String = "contrato.pdf") {
        onAction(SignDocumentAction.OnDocumentPicked(PdfSource(name, 2048L) { documentBytes }))
    }

    private val SignDocumentViewModel.placements get() = state.value.placements

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun pickingAPdfLoadsItsPages() {
        val viewModel = createViewModel()

        viewModel.openDocument()

        val document = viewModel.state.value.document
        assertEquals("contrato.pdf", document?.name)
        assertEquals(3, document?.pageCount)
        assertEquals(0, viewModel.state.value.currentPage)
        assertFalse(viewModel.state.value.hasUnsavedChanges)
    }

    @Test
    fun anInvalidPdfShowsAnError() {
        val viewModel = createViewModel(engine = object : PdfEngine {
            override suspend fun open(bytes: ByteArray): PdfDocument = error("not a PDF")
        })

        viewModel.openDocument()

        assertNull(viewModel.state.value.document)
        assertEquals(SignDocumentError.InvalidPdf, viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun pickingASignaturePlacesItCenteredOnTheCurrentPage() {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnNextPageClick)
        viewModel.onAction(SignDocumentAction.OnAddSignatureClick)
        assertTrue(viewModel.state.value.isPickerOpen)

        viewModel.onAction(SignDocumentAction.OnSignaturePicked(2L))

        val placement = viewModel.placements.single()
        assertEquals(2L, placement.signatureId)
        assertEquals(1, placement.pageIndex)
        assertEquals(0.5f, placement.centerX)
        assertEquals(0.5f, placement.centerY)
        assertEquals(SignDocumentViewModel.DEFAULT_WIDTH_FRACTION, placement.widthFraction)
        assertEquals(placement.id, viewModel.state.value.selectedPlacementId)
        assertFalse(viewModel.state.value.isPickerOpen)
        assertTrue(viewModel.state.value.hasUnsavedChanges)
    }

    @Test
    fun placementsBelongToTheirPage() {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))

        viewModel.onAction(SignDocumentAction.OnNextPageClick)

        assertEquals(1, viewModel.placements.size)
        assertTrue(viewModel.state.value.currentPagePlacements.isEmpty())
        assertNull(viewModel.state.value.selectedPlacementId)
    }

    @Test
    fun pageNavigationStopsAtTheEnds() {
        val viewModel = createViewModel()
        viewModel.openDocument()

        viewModel.onAction(SignDocumentAction.OnPreviousPageClick)
        assertEquals(0, viewModel.state.value.currentPage)

        repeat(5) { viewModel.onAction(SignDocumentAction.OnNextPageClick) }
        assertEquals(2, viewModel.state.value.currentPage)
        assertFalse(viewModel.state.value.canGoToNextPage)
    }

    @Test
    fun transformsAreAccumulatedAndClamped() {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))
        val id = viewModel.placements.single().id

        viewModel.onAction(SignDocumentAction.OnPlacementTransform(id, panX = 0.1f, panY = -0.2f, zoom = 1.5f, rotationDegrees = -30f))
        viewModel.placements.single().let {
            assertEquals(0.6f, it.centerX, 0.0001f)
            assertEquals(0.3f, it.centerY, 0.0001f)
            assertEquals(0.6f, it.widthFraction, 0.0001f)
            assertEquals(330f, it.rotationDegrees, 0.0001f)
        }

        viewModel.onAction(SignDocumentAction.OnPlacementTransform(id, panX = 5f, panY = -5f, zoom = 10f))
        viewModel.placements.single().let {
            assertEquals(1f, it.centerX)
            assertEquals(0f, it.centerY)
            assertEquals(SignDocumentViewModel.MAX_WIDTH_FRACTION, it.widthFraction)
        }

        viewModel.onAction(SignDocumentAction.OnPlacementTransform(id, zoom = 0.001f))
        assertEquals(SignDocumentViewModel.MIN_WIDTH_FRACTION, viewModel.placements.single().widthFraction)
    }

    @Test
    fun deletingAPlacementRemovesItAndItsSelection() {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))
        val id = viewModel.placements.single().id

        viewModel.onAction(SignDocumentAction.OnPlacementDelete(id))

        assertTrue(viewModel.placements.isEmpty())
        assertNull(viewModel.state.value.selectedPlacementId)
        assertFalse(viewModel.state.value.canExport)
    }

    @Test
    fun aNewlyDrawnSignatureIsPlacedAutomatically() = runTest {
        val viewModel = createViewModel()
        viewModel.openDocument()

        viewModel.onAction(SignDocumentAction.OnCreateSignatureClick)
        assertEquals(SignDocumentEvent.NavigateToDrawSignature, viewModel.events.first())
        val newId = repository.saveSignature(SignaturePreviewData.signatures.first().strokes, NOW, name = null)

        assertEquals(newId, viewModel.placements.single().signatureId)

        // Only the first new signature after the request is placed.
        repository.saveSignature(SignaturePreviewData.signatures.first().strokes, NOW, name = null)
        assertEquals(1, viewModel.placements.size)
    }

    @Test
    fun savingSignsThePdfAndMarksTheSignaturesAsUsed() = runTest {
        val viewModel = createViewModel()
        viewModel.openDocument(name = "contrato.pdf")
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(3L))
        viewModel.onAction(SignDocumentAction.OnNextPageClick)
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(3L))

        viewModel.onAction(SignDocumentAction.OnSaveClick)

        val event = assertIs<SignDocumentEvent.SaveFile>(viewModel.events.first())
        assertEquals("contrato_firmado.pdf", event.fileName)
        assertContentEquals(documentBytes, event.bytes)
        assertContentEquals(documentBytes, writer.lastSource)
        assertEquals(setOf(0, 1), writer.lastPathsByPage?.keys)
        assertEquals(NOW, repository.getSignature(3L)?.lastUsedAtMillis)
        assertTrue(viewModel.state.value.hasUnsavedChanges, "unsaved until the file is written")

        viewModel.onAction(SignDocumentAction.OnExported)
        assertFalse(viewModel.state.value.hasUnsavedChanges)
    }

    @Test
    fun sharingEmitsTheSignedFile() = runTest {
        val viewModel = createViewModel()
        viewModel.openDocument(name = "factura.PDF")
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))

        viewModel.onAction(SignDocumentAction.OnShareClick)

        val event = assertIs<SignDocumentEvent.ShareFile>(viewModel.events.first())
        assertEquals("factura_firmado.pdf", event.fileName)
    }

    @Test
    fun aFailedWriteShowsAnError() {
        val viewModel = createViewModel()

        viewModel.onAction(SignDocumentAction.OnExportFailed)

        assertEquals(SignDocumentError.SaveFailed, viewModel.state.value.error)
        viewModel.onAction(SignDocumentAction.OnDismissError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun leavingWithUnsavedSignaturesAsksFirst() = runTest {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))

        viewModel.onAction(SignDocumentAction.OnBackClick)
        assertEquals(DiscardReason.Leave, viewModel.state.value.pendingDiscard)

        viewModel.onAction(SignDocumentAction.OnConfirmDiscard)
        assertNull(viewModel.state.value.pendingDiscard)
        assertEquals(SignDocumentEvent.NavigateBack, viewModel.events.first())
    }

    @Test
    fun changingTheDocumentWithUnsavedSignaturesAsksFirst() = runTest {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))

        viewModel.onAction(SignDocumentAction.OnPickDocumentClick)
        assertEquals(DiscardReason.ChangeDocument, viewModel.state.value.pendingDiscard)
        viewModel.onAction(SignDocumentAction.OnDismissDiscard)
        assertNull(viewModel.state.value.pendingDiscard)

        viewModel.onAction(SignDocumentAction.OnPickDocumentClick)
        viewModel.onAction(SignDocumentAction.OnConfirmDiscard)
        assertEquals(SignDocumentEvent.PickDocument, viewModel.events.first())
    }

    @Test
    fun leavingWithoutChangesNavigatesBackDirectly() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(SignDocumentAction.OnBackClick)

        assertNull(viewModel.state.value.pendingDiscard)
        assertEquals(SignDocumentEvent.NavigateBack, viewModel.events.first())
    }

    @Test
    fun openingAnotherDocumentClearsThePlacements() {
        val viewModel = createViewModel()
        viewModel.openDocument()
        viewModel.onAction(SignDocumentAction.OnSignaturePicked(1L))

        viewModel.openDocument(name = "otro.pdf")

        assertEquals("otro.pdf", viewModel.state.value.document?.name)
        assertTrue(viewModel.placements.isEmpty())
        assertFalse(viewModel.state.value.hasUnsavedChanges)
        assertEquals(SignaturePreviewData.signatures.size, viewModel.state.value.signatures.size)
    }

    private companion object {
        const val NOW = 1_700_000_000_000L
    }
}

/** A4 pages; rendering never completes (no image needed, and it needs no graphics backend). */
private class FakePdfEngine(private val pageCount: Int) : PdfEngine {
    override suspend fun open(bytes: ByteArray): PdfDocument = object : PdfDocument {
        override val pageCount: Int = this@FakePdfEngine.pageCount
        override fun pageInfo(index: Int): PdfPageInfo = A4PageInfo
        override suspend fun renderPage(index: Int, widthPx: Int): ImageBitmap = awaitCancellation()
        override fun close() = Unit
    }
}

/** Returns the source unchanged and remembers what it was asked to write. */
private class RecordingWriter : PdfSignatureWriter {
    var lastSource: ByteArray? = null
    var lastPathsByPage: Map<Int, List<PdfPath>>? = null

    override suspend fun write(source: ByteArray, pathsByPage: Map<Int, List<PdfPath>>): ByteArray {
        lastSource = source
        lastPathsByPage = pathsByPage
        return source
    }
}
