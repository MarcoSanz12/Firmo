package com.marcosanz.firmo.feature.f01_sign_document

import androidx.compose.ui.graphics.ImageBitmap
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import io.github.vinceglb.filekit.PlatformFile

/**
 * A PDF chosen by the user. Decoupled from the file picker so the ViewModel can be tested.
 *
 * @param readBytes reads the whole file; called once, off the main thread.
 */
class PdfSource(
    val name: String,
    val sizeBytes: Long,
    val readBytes: suspend () -> ByteArray,
)

/** The open document: file data and page geometry. */
data class LoadedDocument(
    val name: String,
    val sizeBytes: Long,
    val pages: List<PdfPageInfo>,
) {
    val pageCount: Int get() = pages.size
}

/** Why the discard dialog is shown: what happens if the user confirms. */
enum class DiscardReason { Leave, ChangeDocument }

/** Problems shown to the user in a dialog. */
enum class SignDocumentError {
    /** The chosen file couldn't be opened or rendered. */
    InvalidPdf,

    /** Generating or writing the signed PDF failed; the dialog offers going back to the menu. */
    SaveFailed,

    /** No app could open the saved PDF. */
    OpenFailed,
}

/**
 * "Sign document" UI state.
 *
 * @param pageImage rendering of [renderedPage]; can lag behind [currentPage] while rendering.
 * @param placements every signature placed on the document (all pages).
 * @param signatures saved signatures for the picker, in display order.
 * @param isSaving the signed PDF is being generated or written: a blocking loading screen is shown.
 * @param pendingDiscard reason of the discard confirmation, or `null` when no dialog is shown.
 * @param isSavedDialogOpen the signed PDF was saved: the success dialog (open / share / menu) is shown.
 */
data class SignDocumentState(
    val document: LoadedDocument? = null,
    val currentPage: Int = 0,
    val pageImage: ImageBitmap? = null,
    val renderedPage: Int = -1,
    val placements: List<PlacedSignature> = emptyList(),
    val selectedPlacementId: String? = null,
    val signatures: List<Signature> = emptyList(),
    val isPickerOpen: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val pendingDiscard: DiscardReason? = null,
    val isSavedDialogOpen: Boolean = false,
    val error: SignDocumentError? = null,
) {
    val currentPageInfo: PdfPageInfo? get() = document?.pages?.getOrNull(currentPage)

    /** Placements of the page on screen. */
    val currentPagePlacements: List<PlacedSignature>
        get() = placements.filter { it.pageIndex == currentPage }

    val canGoToPreviousPage: Boolean get() = currentPage > 0
    val canGoToNextPage: Boolean get() = document != null && currentPage < document.pageCount - 1

    /** Saving / sharing needs at least one signature on the document. */
    val canExport: Boolean get() = document != null && placements.isNotEmpty() && !isSaving
}

/** User intents of the "Sign document" screen. */
sealed interface SignDocumentAction {
    data object OnPickDocumentClick : SignDocumentAction
    data class OnDocumentPicked(val source: PdfSource) : SignDocumentAction
    data object OnPreviousPageClick : SignDocumentAction
    data object OnNextPageClick : SignDocumentAction

    /**
     * The visible part of the page changed (zoom / pan).
     *
     * @param zoom page magnification (1 = page fitted).
     * @param visibleCenterX center of the visible area as a fraction of the page width.
     * @param visibleCenterY center of the visible area as a fraction of the page height.
     */
    data class OnPageViewportChange(
        val zoom: Float,
        val visibleCenterX: Float,
        val visibleCenterY: Float,
    ) : SignDocumentAction

    data object OnAddSignatureClick : SignDocumentAction
    data object OnDismissPicker : SignDocumentAction
    data class OnSignaturePicked(val signatureId: Long) : SignDocumentAction

    /** "Add new signature": draw one; it is placed automatically when saved. */
    data object OnCreateSignatureClick : SignDocumentAction

    /** Selects a placement, or clears the selection with `null`. */
    data class OnPlacementSelect(val placementId: String?) : SignDocumentAction

    /**
     * Incremental gesture on a placement.
     *
     * @param panX horizontal move as a fraction of the page width.
     * @param panY vertical move as a fraction of the page height.
     * @param zoom size multiplier (1 = unchanged).
     * @param rotationDegrees clockwise rotation to add.
     */
    data class OnPlacementTransform(
        val placementId: String,
        val panX: Float = 0f,
        val panY: Float = 0f,
        val zoom: Float = 1f,
        val rotationDegrees: Float = 0f,
    ) : SignDocumentAction

    data class OnPlacementDelete(val placementId: String) : SignDocumentAction

    data object OnSaveClick : SignDocumentAction
    data object OnShareClick : SignDocumentAction

    /** The signed PDF was written to [file], the location chosen in the save dialog. */
    data class OnFileSaved(val file: PlatformFile) : SignDocumentAction

    /** The signed PDF was handed to the share sheet. */
    data object OnFileShared : SignDocumentAction

    /** The user closed the save dialog without choosing a location. */
    data object OnSaveCancelled : SignDocumentAction

    /** Writing the signed file (to the chosen location or the share cache) failed. */
    data object OnExportFailed : SignDocumentAction

    /** "Saved" dialog: open the saved PDF with the default app. */
    data object OnOpenSavedClick : SignDocumentAction

    /** "Saved" dialog: share the saved PDF. */
    data object OnShareSavedClick : SignDocumentAction

    /** "Saved" dialog closed (tap outside / back): stay on the document. */
    data object OnDismissSavedDialog : SignDocumentAction

    /** "Back to main menu" from the saved or the save-failed dialog. */
    data object OnBackToMenuClick : SignDocumentAction

    /** Opening the saved PDF failed (e.g. no app can open PDFs). */
    data object OnOpenSavedFailed : SignDocumentAction

    data object OnBackClick : SignDocumentAction
    data object OnConfirmDiscard : SignDocumentAction
    data object OnDismissDiscard : SignDocumentAction
    data object OnDismissError : SignDocumentAction
}

/** One-off effects emitted by [SignDocumentViewModel]. */
sealed interface SignDocumentEvent {
    /** Open the system file picker for PDFs. */
    data object PickDocument : SignDocumentEvent

    /**
     * Ask where to save [bytes]. [documentName] is the original file name; the screen turns it into
     * the localized signed name (see [SignDocumentViewModel.signedFileName]).
     */
    class SaveFile(val bytes: ByteArray, val documentName: String) : SignDocumentEvent

    /** Hand [bytes] to the share sheet, named after [documentName] like [SaveFile]. */
    class ShareFile(val bytes: ByteArray, val documentName: String) : SignDocumentEvent

    /** Open the saved signed PDF with the platform's default app. */
    data class OpenSavedFile(val file: PlatformFile) : SignDocumentEvent

    /** Hand the saved signed PDF to the share sheet. */
    data class ShareSavedFile(val file: PlatformFile) : SignDocumentEvent

    data object NavigateToDrawSignature : SignDocumentEvent
    data object NavigateBack : SignDocumentEvent

    /** Go back to the main menu, dropping every screen above it. */
    data object NavigateToHome : SignDocumentEvent
}
