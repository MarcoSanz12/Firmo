package com.marcosanz.firmo.feature.f01_sign_document

import androidx.lifecycle.viewModelScope
import com.marcosanz.firmo.core.pdf.PdfDocument
import com.marcosanz.firmo.core.pdf.PdfEngine
import com.marcosanz.firmo.core.presentation.MviViewModel
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.usecase.MarkSignaturesUsedUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignaturesUseCase
import com.marcosanz.firmo.domain.usecase.SignPdfUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
            SignDocumentAction.OnExported -> updateState { copy(hasUnsavedChanges = false) }
            SignDocumentAction.OnExportFailed -> updateState { copy(error = SignDocumentError.SaveFailed) }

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
        renderCurrentPage()
    }

    private fun renderCurrentPage() {
        val document = openDocument ?: return
        val page = state.value.currentPage
        val info = state.value.document?.pages?.getOrNull(page) ?: return
        val widthPx = (info.widthPt * RENDER_SCALE).roundToInt().coerceIn(MIN_RENDER_WIDTH_PX, MAX_RENDER_WIDTH_PX)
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

    /** Places signature [signatureId] centered on the visible page and selects it. */
    private fun place(signatureId: Long) {
        val current = state.value
        if (current.document == null) return
        val signature = current.signatures.firstOrNull { it.id == signatureId } ?: return
        val placement = PlacedSignature(
            id = "placement-${nextPlacementId++}",
            signatureId = signature.id,
            strokes = signature.strokes,
            pageIndex = current.currentPage,
            centerX = 0.5f,
            centerY = 0.5f,
            widthFraction = DEFAULT_WIDTH_FRACTION,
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
        updateState { copy(isSaving = true, selectedPlacementId = null) }
        viewModelScope.launch {
            try {
                val signed = signPdf(bytes, document.pages, current.placements)
                markSignaturesUsed(current.placements.mapTo(mutableSetOf()) { it.signatureId })
                val fileName = signedFileName(document.name)
                sendEvent(
                    if (share) {
                        SignDocumentEvent.ShareFile(signed, fileName)
                    } else {
                        SignDocumentEvent.SaveFile(signed, fileName)
                    },
                )
                updateState { copy(isSaving = false) }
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

        /** "contrato.pdf" → "contrato_firmado.pdf". */
        fun signedFileName(originalName: String): String =
            originalName.removeSuffix(".pdf").removeSuffix(".PDF") + "_firmado.pdf"

        /** Wraps an angle into `[0, 360)`. */
        fun normalizeDegrees(degrees: Float): Float = ((degrees % 360f) + 360f) % 360f
    }
}
