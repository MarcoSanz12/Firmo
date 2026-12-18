package com.marcosanz.firmo.feature.f01_sign_document

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.pdf.PdfDocument
import com.marcosanz.firmo.core.pdf.PdfEngine
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.usecase.MarkSignaturesUsedUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.SignPdfUseCase
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Visible part of the page: zoom and the visible center as page fractions. */
private data class PageViewport(
    val zoom: Float = 1f,
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
)

/**
 * "Sign document" ViewModel: opens the PDF, renders the visible page, keeps the placed
 * signatures (position, size and rotation relative to the page) and produces the signed file.
 *
 * The original bytes and the open [PdfDocument] live here, not in the state: they are large
 * and never shown directly.
 */
class SignDocumentViewModel(
    observeSignatures: ObserveSignaturesUseCase,
    private val pdfEngine: PdfEngine,
    private val signPdf: SignPdfUseCase,
    private val markSignaturesUsed: MarkSignaturesUsedUseCase,
) : MviViewModel<SignDocumentState, SignDocumentAction, SignDocumentEvent>(SignDocumentState()) {

    private var sourceBytes: ByteArray? = null
    private var openDocument: PdfDocument? = null
    private var renderJob: Job? = null
    private var nextPlacementId = 0

    /** Visible part of the current page, reported by the screen (zoom / pan). */
    private var viewport = PageViewport()

    /** Whether the current page is rendered at the higher (zoomed-in) resolution. */
    private var isHighResolution = false

    /** Where the last signed PDF was saved, for the "open" / "share" buttons of the saved dialog. */
    private var savedFile: PlatformFile? = null

    /** Ids that existed when the user went to draw a new signature, or `null` if not waiting. */
    private var idsBeforeNewSignature: Set<Long>? = null

    init {
        observeSignatures()
            .onEach { signatures ->
                updateState { copy(signatures = signatures) }
                placeNewlyCreatedSignature()
            }
            .launchIn(viewModelScope)
    }

    override fun onAction(action: SignDocumentAction) {
        when (action) {
            SignDocumentAction.OnPickDocumentClick ->
                if (state.value.hasUnsavedChanges) {
                    updateState { copy(pendingDiscard = DiscardReason.ChangeDocument) }
                } else {
                    sendEvent(SignDocumentEvent.PickDocument)
                }

            is SignDocumentAction.OnDocumentPicked -> openDocument(action.source)
            SignDocumentAction.OnPreviousPageClick -> goToPage(state.value.currentPage - 1)
            SignDocumentAction.OnNextPageClick -> goToPage(state.value.currentPage + 1)
            is SignDocumentAction.OnPageViewportChange -> onViewportChange(action)

            SignDocumentAction.OnAddSignatureClick ->
                if (state.value.document != null) updateState { copy(isPickerOpen = true) }

            SignDocumentAction.OnDismissPicker -> updateState { copy(isPickerOpen = false) }
            is SignDocumentAction.OnSignaturePicked -> {
                updateState { copy(isPickerOpen = false) }
                place(action.signatureId)
            }

            SignDocumentAction.OnCreateSignatureClick -> {
                idsBeforeNewSignature = state.value.signatures.mapTo(mutableSetOf()) { it.id }
                updateState { copy(isPickerOpen = false) }
                sendEvent(SignDocumentEvent.NavigateToDrawSignature)
            }

            is SignDocumentAction.OnPlacementSelect -> updateState { copy(selectedPlacementId = action.placementId) }
            is SignDocumentAction.OnPlacementTransform -> transform(action)
            is SignDocumentAction.OnPlacementDelete -> updateState {
                copy(
                    placements = placements.filterNot { it.id == action.placementId },
                    selectedPlacementId = selectedPlacementId.takeIf { it != action.placementId },
                    hasUnsavedChanges = true,
                )
            }

            SignDocumentAction.OnSaveClick -> export(share = false)
            SignDocumentAction.OnShareClick -> export(share = true)
            is SignDocumentAction.OnFileSaved -> {
                savedFile = action.file
                updateState {
                    copy(
                        isSaving = false,
                        hasUnsavedChanges = false,
                        isSavedDialogOpen = true
                    )
                }
            }

            SignDocumentAction.OnFileShared -> updateState {
                copy(
                    isSaving = false,
                    hasUnsavedChanges = false
                )
            }

            SignDocumentAction.OnSaveCancelled -> updateState { copy(isSaving = false) }
            SignDocumentAction.OnExportFailed ->
                updateState { copy(isSaving = false, error = SignDocumentError.SaveFailed) }

            SignDocumentAction.OnOpenSavedClick ->
                savedFile?.let { sendEvent(SignDocumentEvent.OpenSavedFile(it)) }

            SignDocumentAction.OnShareSavedClick ->
                savedFile?.let { sendEvent(SignDocumentEvent.ShareSavedFile(it)) }

            SignDocumentAction.OnOpenSavedFailed -> updateState { copy(error = SignDocumentError.OpenFailed) }
            SignDocumentAction.OnBackToMenuClick, SignDocumentAction.OnDismissSavedDialog -> {
                updateState { copy(isSavedDialogOpen = false, error = null) }
                sendEvent(SignDocumentEvent.NavigateToHome)
            }

            SignDocumentAction.OnBackClick ->
                if (state.value.hasUnsavedChanges) {
                    updateState { copy(pendingDiscard = DiscardReason.Leave) }
                } else {
                    sendEvent(SignDocumentEvent.NavigateBack)
                }

            SignDocumentAction.OnConfirmDiscard -> {
                val reason = state.value.pendingDiscard ?: return
                updateState { copy(pendingDiscard = null) }
                when (reason) {
                    DiscardReason.Leave -> sendEvent(SignDocumentEvent.NavigateBack)
                    DiscardReason.ChangeDocument -> sendEvent(SignDocumentEvent.PickDocument)
                }
            }

            SignDocumentAction.OnDismissDiscard -> updateState { copy(pendingDiscard = null) }
            SignDocumentAction.OnDismissError -> updateState { copy(error = null) }
        }
    }

    private fun openDocument(source: PdfSource) {
        updateState { copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val bytes = source.readBytes()
                val document = pdfEngine.open(bytes)
                closeDocument()
                sourceBytes = bytes
                openDocument = document
                resetViewport()
                updateState {
                    SignDocumentState(
                        signatures = signatures,
                        document = LoadedDocument(
                            name = source.name,
                            sizeBytes = source.sizeBytes,
                            pages = List(document.pageCount) { document.pageInfo(it) },
                        ),
                    )
                }
                renderCurrentPage()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                updateState { copy(isLoading = false, error = SignDocumentError.InvalidPdf) }
            }
        }
    }

    private fun goToPage(page: Int) {
        val document = state.value.document ?: return
        if (page !in 0 until document.pageCount || page == state.value.currentPage) return
        updateState { copy(currentPage = page, selectedPlacementId = null) }
        // The screen shows the new page fitted.
        resetViewport()
        renderCurrentPage()
    }

    private fun resetViewport() {
        viewport = PageViewport()
        isHighResolution = false
    }

    /**
     * Remembers what is visible (to place new signatures there) and switches the rendering
     * resolution when zooming in or back out. The thresholds differ so small zoom changes around
     * one value don't re-render the page over and over.
     */
    private fun onViewportChange(action: SignDocumentAction.OnPageViewportChange) {
        viewport = PageViewport(action.zoom, action.visibleCenterX, action.visibleCenterY)
        val highResolution = if (isHighResolution) {
            action.zoom > LOW_RESOLUTION_BELOW_ZOOM
        } else {
            action.zoom >= HIGH_RESOLUTION_FROM_ZOOM
        }
        if (highResolution != isHighResolution) {
            isHighResolution = highResolution
            renderCurrentPage()
        }
    }

    private fun renderCurrentPage() {
        val document = openDocument ?: return
        val page = state.value.currentPage
        val info = state.value.document?.pages?.getOrNull(page) ?: return
        val widthPx = if (isHighResolution) {
            (info.widthPt * RENDER_SCALE * ZOOMED_RENDER_FACTOR).roundToInt()
                .coerceIn(MIN_RENDER_WIDTH_PX, MAX_ZOOMED_RENDER_WIDTH_PX)
        } else {
            (info.widthPt * RENDER_SCALE).roundToInt()
                .coerceIn(MIN_RENDER_WIDTH_PX, MAX_RENDER_WIDTH_PX)
        }
        // The previous image of this page stays on screen until the new one is ready.
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            try {
                val image = document.renderPage(page, widthPx)
                updateState { copy(pageImage = image, renderedPage = page) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                updateState { copy(error = SignDocumentError.InvalidPdf) }
            }
        }
    }

    /**
     * Places signature [signatureId] in the center of the visible area and selects it. When the
     * page is zoomed in, it is made proportionally smaller so it appears at the usual size.
     */
    private fun place(signatureId: Long) {
        val current = state.value
        if (current.document == null) return
        val signature = current.signatures.firstOrNull { it.id == signatureId } ?: return
        val placement = PlacedSignature(
            id = "placement-${nextPlacementId++}",
            signatureId = signature.id,
            strokes = signature.strokes,
            pageIndex = current.currentPage,
            centerX = viewport.centerX,
            centerY = viewport.centerY,
            widthFraction = (DEFAULT_WIDTH_FRACTION / viewport.zoom)
                .coerceIn(MIN_WIDTH_FRACTION, MAX_WIDTH_FRACTION),
            rotationDegrees = 0f,
        )
        updateState {
            copy(
                placements = placements + placement,
                selectedPlacementId = placement.id,
                hasUnsavedChanges = true,
            )
        }
    }

    /** After drawing a new signature, place it as soon as it shows up in the list. */
    private fun placeNewlyCreatedSignature() {
        val previousIds = idsBeforeNewSignature ?: return
        val created = state.value.signatures.firstOrNull { it.id !in previousIds } ?: return
        idsBeforeNewSignature = null
        place(created.id)
    }

    private fun transform(action: SignDocumentAction.OnPlacementTransform) = updateState {
        copy(
            placements = placements.map { placement ->
                if (placement.id != action.placementId) return@map placement
                placement.copy(
                    centerX = (placement.centerX + action.panX).coerceIn(0f, 1f),
                    centerY = (placement.centerY + action.panY).coerceIn(0f, 1f),
                    widthFraction = (placement.widthFraction * action.zoom)
                        .coerceIn(MIN_WIDTH_FRACTION, MAX_WIDTH_FRACTION),
                    rotationDegrees = normalizeDegrees(placement.rotationDegrees + action.rotationDegrees),
                )
            },
            hasUnsavedChanges = true,
        )
    }

    private fun export(share: Boolean) {
        val current = state.value
        val document = current.document ?: return
        val bytes = sourceBytes ?: return
        if (!current.canExport) return
        // isSaving stays on until the screen reports the file as written (or failed / cancelled).
        updateState { copy(isSaving = true, selectedPlacementId = null) }
        viewModelScope.launch {
            try {
                val signed = signPdf(bytes, document.pages, current.placements)
                markSignaturesUsed(current.placements.mapTo(mutableSetOf()) { it.signatureId })
                sendEvent(
                    if (share) {
                        SignDocumentEvent.ShareFile(signed, document.name)
                    } else {
                        SignDocumentEvent.SaveFile(signed, document.name)
                    },
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                updateState { copy(isSaving = false, error = SignDocumentError.SaveFailed) }
            }
        }
    }

    private fun closeDocument() {
        renderJob?.cancel()
        openDocument?.close()
        openDocument = null
        sourceBytes = null
    }

    override fun onCleared() {
        closeDocument()
        super.onCleared()
    }

    companion object {
        /** Width of a newly placed signature, as a fraction of the page width. */
        const val DEFAULT_WIDTH_FRACTION = 0.4f
        const val MIN_WIDTH_FRACTION = 0.05f
        const val MAX_WIDTH_FRACTION = 1f

        /** Pixels per PDF point when rendering (2 ≈ sharp on phones without being huge). */
        private const val RENDER_SCALE = 2f
        private const val MIN_RENDER_WIDTH_PX = 600
        private const val MAX_RENDER_WIDTH_PX = 1800

        /** Extra resolution when zoomed in (A4: 1190 → 2380 px wide). */
        private const val ZOOMED_RENDER_FACTOR = 2f

        /** Upper bound of the zoomed rendering, to keep the bitmap around 40 MB at most. */
        private const val MAX_ZOOMED_RENDER_WIDTH_PX = 2600
        private const val HIGH_RESOLUTION_FROM_ZOOM = 1.5f
        private const val LOW_RESOLUTION_BELOW_ZOOM = 1.2f

        /**
         * Appends the localized [signedSuffix] to the document name:
         * ("contract.pdf", "signed") → "contract_signed.pdf".
         */
        fun signedFileName(originalName: String, signedSuffix: String): String {
            val baseName = if (originalName.endsWith(".pdf", ignoreCase = true)) {
                originalName.dropLast(".pdf".length)
            } else {
                originalName
            }
            return "${baseName}_$signedSuffix.pdf"
        }

        /** Wraps an angle into `[0, 360)`. */
        fun normalizeDegrees(degrees: Float): Float = ((degrees % 360f) + 360f) % 360f
    }
}
