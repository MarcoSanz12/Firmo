package com.marcosanz.firmo.feature.f01_sign_document

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import com.marcosanz.firmo.resources.sign_document_drop_hint
import com.marcosanz.firmo.resources.sign_document_drop_release
import com.marcosanz.firmo.ui.files.rememberFileDropTarget
import io.github.vinceglb.filekit.extension
import com.marcosanz.firmo.ui.components.FirmoSheet
import com.marcosanz.firmo.ui.components.FirmoSheetEdge
import com.marcosanz.firmo.ui.components.FirmoSheetState
import com.marcosanz.firmo.ui.components.FirmoSheetValue
import com.marcosanz.firmo.ui.components.insetBySheet
import com.marcosanz.firmo.ui.components.rememberFirmoSheetState
import com.marcosanz.firmo.resources.sign_document_hide_tools
import com.marcosanz.firmo.resources.sign_document_show_tools
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.marcosanz.firmo.core.format.rememberLocalizedFormatter
import com.marcosanz.firmo.core.pdf.A4PageInfo
import com.marcosanz.firmo.core.pdf.blankPageImage
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_cancel
import com.marcosanz.firmo.resources.action_close
import com.marcosanz.firmo.resources.ic_check_circle
import com.marcosanz.firmo.resources.ic_info
import com.marcosanz.firmo.resources.sign_document_back_to_menu
import com.marcosanz.firmo.resources.sign_document_error_open_failed
import com.marcosanz.firmo.resources.sign_document_error_save_failed_title
import com.marcosanz.firmo.resources.sign_document_open_signed
import com.marcosanz.firmo.resources.sign_document_saved_message
import com.marcosanz.firmo.resources.sign_document_saved_title
import com.marcosanz.firmo.resources.sign_document_saving
import com.marcosanz.firmo.resources.sign_document_signed_file_suffix
import com.marcosanz.firmo.resources.sign_document_share_signed
import com.marcosanz.firmo.resources.action_ok
import com.marcosanz.firmo.resources.file_size_kb
import com.marcosanz.firmo.resources.file_size_mb
import com.marcosanz.firmo.resources.ic_add
import com.marcosanz.firmo.resources.ic_chevron_left
import com.marcosanz.firmo.resources.ic_chevron_right
import com.marcosanz.firmo.resources.ic_download
import com.marcosanz.firmo.resources.ic_edit_document
import com.marcosanz.firmo.resources.ic_folder_open
import com.marcosanz.firmo.resources.ic_share
import com.marcosanz.firmo.resources.sign_document_add_signature
import com.marcosanz.firmo.resources.sign_document_back_description
import com.marcosanz.firmo.resources.sign_document_change
import com.marcosanz.firmo.resources.sign_document_discard_confirm
import com.marcosanz.firmo.resources.sign_document_discard_message
import com.marcosanz.firmo.resources.sign_document_discard_title
import com.marcosanz.firmo.resources.sign_document_empty_message
import com.marcosanz.firmo.resources.sign_document_empty_title
import com.marcosanz.firmo.resources.sign_document_error_invalid_pdf
import com.marcosanz.firmo.resources.sign_document_error_save_failed
import com.marcosanz.firmo.resources.sign_document_error_title
import com.marcosanz.firmo.resources.sign_document_hint
import com.marcosanz.firmo.resources.sign_document_next_page
import com.marcosanz.firmo.resources.sign_document_page
import com.marcosanz.firmo.resources.sign_document_page_description
import com.marcosanz.firmo.resources.sign_document_pick
import com.marcosanz.firmo.resources.sign_document_previous_page
import com.marcosanz.firmo.resources.sign_document_save
import com.marcosanz.firmo.resources.sign_document_save_pdf
import com.marcosanz.firmo.resources.sign_document_share
import com.marcosanz.firmo.resources.sign_document_title
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.ui.components.FirmoActionDialog
import com.marcosanz.firmo.ui.components.FirmoAlertDialog
import com.marcosanz.firmo.ui.components.FirmoLoadingDialog
import com.marcosanz.firmo.ui.components.FirmoButtonSize
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.components.FirmoIconCircle
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.components.PdfPageView
import com.marcosanz.firmo.ui.components.rememberPdfPageZoomState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import com.marcosanz.firmo.ui.files.rememberFileShareLauncher
import com.marcosanz.firmo.ui.preview.FormFactorPreviews
import com.marcosanz.firmo.ui.signature.SignaturePickerContent
import com.marcosanz.firmo.ui.signature.SignaturePickerSheet
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.ui.theme.FirmoTheme
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFileSaverLauncher
import io.github.vinceglb.filekit.dialogs.openFileWithDefaultApplication
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.size
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Wires [SignDocumentViewModel] to [SignDocumentScreen] and runs the platform side of its
 * events: the PDF picker, the "save as" dialog and the share sheet (FileKit).
 */
@Composable
fun SignDocumentScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToDrawSignature: () -> Unit,
    viewModel: SignDocumentViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val shareFile = rememberFileShareLauncher()
    // "signed", "firmado", "signé"… appended to the name of the signed PDF.
    val signedSuffix = stringResource(Res.string.sign_document_signed_file_suffix)

    // Signed bytes waiting for the user to choose where to save them.
    var pendingSave by remember { mutableStateOf<ByteArray?>(null) }

    val pickerLauncher = rememberFilePickerLauncher(type = FileKitType.File("pdf")) { file ->
        if (file == null) return@rememberFilePickerLauncher
        viewModel.onAction(SignDocumentAction.OnDocumentPicked(file.toPdfSource()))
    }

    val saverLauncher = rememberFileSaverLauncher(
        dialogSettings = FileKitDialogSettings.createDefault(),
    ) { file ->
        val bytes = pendingSave
        pendingSave = null
        if (file == null || bytes == null) {
            viewModel.onAction(SignDocumentAction.OnSaveCancelled)
            return@rememberFileSaverLauncher
        }
        scope.launch {
            if (writeSignedFile(file, bytes, viewModel::onAction)) {
                viewModel.onAction(SignDocumentAction.OnFileSaved(file))
            }
        }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            SignDocumentEvent.PickDocument -> pickerLauncher.launch()
            is SignDocumentEvent.SaveFile -> {
                pendingSave = event.bytes
                saverLauncher.launch(
                    suggestedName = SignDocumentViewModel.signedFileName(event.documentName, signedSuffix)
                        .removeSuffix(".pdf"),
                    defaultExtension = "pdf",
                )
            }

            is SignDocumentEvent.ShareFile -> scope.launch {
                val fileName = SignDocumentViewModel.signedFileName(event.documentName, signedSuffix)
                val file = PlatformFile(FileKit.cacheDir, fileName)
                if (writeSignedFile(file, event.bytes, viewModel::onAction)) {
                    shareFile?.invoke(file)
                    viewModel.onAction(SignDocumentAction.OnFileShared)
                }
            }

            is SignDocumentEvent.OpenSavedFile ->
                try {
                    FileKit.openFileWithDefaultApplication(event.file)
                } catch (_: Exception) {
                    viewModel.onAction(SignDocumentAction.OnOpenSavedFailed)
                }

            is SignDocumentEvent.ShareSavedFile -> shareFile?.invoke(event.file)
            SignDocumentEvent.NavigateToDrawSignature -> onNavigateToDrawSignature()
            SignDocumentEvent.NavigateBack -> onNavigateBack()
            SignDocumentEvent.NavigateToHome -> onNavigateToHome()
        }
    }

    SignDocumentScreen(
        state = state,
        onAction = viewModel::onAction,
        canShare = shareFile != null,
    )
}

/** Writes [bytes] to [file]; on failure reports it and returns `false`. */
private suspend fun writeSignedFile(
    file: PlatformFile,
    bytes: ByteArray,
    onAction: (SignDocumentAction) -> Unit,
): Boolean = try {
    file.write(bytes)
    true
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    onAction(SignDocumentAction.OnExportFailed)
    false
}

/** Signed PDF saved: open it, share it or go back to the main menu. */
@Composable
private fun SavedDialog(onAction: (SignDocumentAction) -> Unit, canShare: Boolean) {
    FirmoActionDialog(
        title = stringResource(Res.string.sign_document_saved_title),
        message = stringResource(Res.string.sign_document_saved_message),
        onDismiss = { onAction(SignDocumentAction.OnDismissSavedDialog) },
        icon = painterResource(Res.drawable.ic_check_circle),
        iconContentColor = MaterialTheme.colorScheme.primary,
    ) {
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_open_signed),
            onClick = { onAction(SignDocumentAction.OnOpenSavedClick) },
            leadingIcon = painterResource(Res.drawable.ic_edit_document),
            modifier = Modifier.fillMaxWidth(),
        )
        if (canShare) {
            FirmoPillButton(
                text = stringResource(Res.string.sign_document_share_signed),
                onClick = { onAction(SignDocumentAction.OnShareSavedClick) },
                variant = FirmoButtonVariant.Tonal,
                leadingIcon = painterResource(Res.drawable.ic_share),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_back_to_menu),
            onClick = { onAction(SignDocumentAction.OnBackToMenuClick) },
            variant = FirmoButtonVariant.Neutral,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Saving failed: go back to the main menu, or close and try again. */
@Composable
private fun SaveFailedDialog(onAction: (SignDocumentAction) -> Unit) {
    FirmoActionDialog(
        title = stringResource(Res.string.sign_document_error_save_failed_title),
        message = stringResource(Res.string.sign_document_error_save_failed),
        onDismiss = { onAction(SignDocumentAction.OnDismissError) },
        icon = painterResource(Res.drawable.ic_info),
        iconContentColor = MaterialTheme.colorScheme.error,
    ) {
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_back_to_menu),
            onClick = { onAction(SignDocumentAction.OnBackToMenuClick) },
            modifier = Modifier.fillMaxWidth(),
        )
        FirmoPillButton(
            text = stringResource(Res.string.action_close),
            onClick = { onAction(SignDocumentAction.OnDismissError) },
            variant = FirmoButtonVariant.Neutral,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Width of the side panel (signature list and save / share) in expanded layouts. */
private val SidePanelWidth = 360.dp

/**
 * Stateless "Sign document" screen.
 *
 * - No document: an empty state to choose a PDF.
 * - Compact: header (file name, size, "Change"), page navigation, the page with its signatures
 *   and a bottom bar with "Add signature", "Save" and "Share"; the signature picker is a bottom
 *   sheet.
 * - Expanded (wide landscape): the page on the left and a side panel with the signature list and
 *   the save / share actions.
 *
 * @param canShare whether the platform has a share sheet (hidden on desktop).
 */
@Composable
fun SignDocumentScreen(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    modifier: Modifier = Modifier,
    canShare: Boolean = true,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AdaptiveBoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            val expanded = this.expanded
            val pageMargin = if (expanded) spacing.xl else spacing.pageMargin
            val document = state.document

            Column(modifier = Modifier.fillMaxSize()) {
                FirmoHeader(
                    title = document?.name ?: stringResource(Res.string.sign_document_title),
                    subtitle = document?.let { formatFileSize(it.sizeBytes) },
                    onBack = { onAction(SignDocumentAction.OnBackClick) },
                    backDescription = stringResource(Res.string.sign_document_back_description),
                    horizontalPadding = pageMargin,
                ) {
                    if (document != null) {
                        FirmoPillButton(
                            text = stringResource(Res.string.sign_document_change),
                            onClick = { onAction(SignDocumentAction.OnPickDocumentClick) },
                            variant = FirmoButtonVariant.Tonal,
                            size = FirmoButtonSize.Small,
                            leadingIcon = painterResource(Res.drawable.ic_folder_open),
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        document == null && state.isLoading -> CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                        )

                        document == null -> SignDocumentDropArea(
                            onAction = onAction,
                            modifier = Modifier.fillMaxSize().padding(pageMargin),
                        )

                        expanded -> SignDocumentExpandedContent(state, onAction, canShare)
                        else -> SignDocumentCompactContent(state, onAction, canShare, pageMargin)
                    }
                }
            }

            if (state.isPickerOpen && !expanded) {
                SignaturePickerSheet(
                    signatures = state.signatures,
                    onSignatureClick = { onAction(SignDocumentAction.OnSignaturePicked(it)) },
                    onCreateClick = { onAction(SignDocumentAction.OnCreateSignatureClick) },
                    onDismiss = { onAction(SignDocumentAction.OnDismissPicker) },
                )
            }
        }

        // Unsaved signatures: system back asks before leaving, like the header's back button.
        NavigationBackHandler(
            state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
            isBackEnabled = state.hasUnsavedChanges,
            onBackCompleted = { onAction(SignDocumentAction.OnBackClick) },
        )

        if (state.pendingDiscard != null) {
            FirmoAlertDialog(
                title = stringResource(Res.string.sign_document_discard_title),
                message = stringResource(Res.string.sign_document_discard_message),
                confirmText = stringResource(Res.string.sign_document_discard_confirm),
                dismissText = stringResource(Res.string.action_cancel),
                onConfirm = { onAction(SignDocumentAction.OnConfirmDiscard) },
                onDismiss = { onAction(SignDocumentAction.OnDismissDiscard) },
                confirmVariant = FirmoButtonVariant.Destructive,
            )
        }

        // Blocks the whole app (taps and back) while the signed PDF is generated and written.
        if (state.isSaving) {
            FirmoLoadingDialog(message = stringResource(Res.string.sign_document_saving))
        }

        if (state.isSavedDialogOpen) {
            SavedDialog(onAction = onAction, canShare = canShare)
        }

        when (val error = state.error) {
            null -> Unit
            SignDocumentError.SaveFailed -> SaveFailedDialog(onAction = onAction)
            SignDocumentError.InvalidPdf, SignDocumentError.OpenFailed -> FirmoAlertDialog(
                title = stringResource(Res.string.sign_document_error_title),
                message = stringResource(
                    if (error == SignDocumentError.InvalidPdf) {
                        Res.string.sign_document_error_invalid_pdf
                    } else {
                        Res.string.sign_document_error_open_failed
                    },
                ),
                confirmText = stringResource(Res.string.action_ok),
                dismissText = null,
                onConfirm = { onAction(SignDocumentAction.OnDismissError) },
                onDismiss = { onAction(SignDocumentAction.OnDismissError) },
            )
        }
    }
}

@Composable
private fun SignDocumentCompactContent(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    canShare: Boolean,
    pageMargin: Dp,
) {
    val sheetState = rememberFirmoSheetState(FirmoSheetEdge.Bottom)
    Column(modifier = Modifier.fillMaxSize()) {
        PageNavigator(state = state, onAction = onAction, modifier = Modifier.padding(horizontal = pageMargin))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // The page shrinks with the sheet (also while dragging), so it is never covered.
            SignDocumentPage(
                state = state,
                onAction = onAction,
                modifier = Modifier.fillMaxSize().insetBySheet(sheetState),
            )
            FirmoSheet(
                state = sheetState,
                handleDescription = toolsHandleDescription(sheetState),
                modifier = Modifier.fillMaxSize(),
            ) {
                Column {
                    if (state.selectedPlacementId != null) {
                        TransformHint(modifier = Modifier.padding(horizontal = pageMargin))
                    }
                    CompactToolsBar(state, onAction, canShare, pageMargin)
                }
            }
        }
    }
}

/** "Hide tools" / "Show tools", depending on where the sheet is heading. */
@Composable
private fun toolsHandleDescription(sheetState: FirmoSheetState): String = stringResource(
    if (sheetState.targetValue == FirmoSheetValue.Expanded) {
        Res.string.sign_document_hide_tools
    } else {
        Res.string.sign_document_show_tools
    },
)

/** Bottom bar of the compact layout: "Add signature", "Save" and "Share". */
@Composable
private fun CompactToolsBar(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    canShare: Boolean,
    pageMargin: Dp,
) {
    val spacing = FirmoTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = pageMargin, vertical = spacing.md),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_add_signature),
            onClick = { onAction(SignDocumentAction.OnAddSignatureClick) },
            variant = FirmoButtonVariant.Tonal,
            leadingIcon = painterResource(Res.drawable.ic_add),
            modifier = Modifier.weight(1f),
        )
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_save),
            onClick = { onAction(SignDocumentAction.OnSaveClick) },
            leadingIcon = painterResource(Res.drawable.ic_download),
            enabled = state.canExport,
            modifier = Modifier.weight(1f),
        )
        if (canShare) ShareButton(state = state, onAction = onAction)
    }
}

@Composable
private fun SignDocumentExpandedContent(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    canShare: Boolean,
) {
    val spacing = FirmoTheme.spacing
    val sheetState = rememberFirmoSheetState(FirmoSheetEdge.End)
    Box(modifier = Modifier.fillMaxSize()) {
        // Navigator and page shrink with the side sheet (also while dragging).
        Column(modifier = Modifier.fillMaxSize().insetBySheet(sheetState)) {
            PageNavigator(state = state, onAction = onAction, modifier = Modifier.padding(horizontal = spacing.xl))
            SignDocumentPage(
                state = state,
                onAction = onAction,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
        FirmoSheet(
            state = sheetState,
            handleDescription = toolsHandleDescription(sheetState),
            modifier = Modifier.fillMaxSize(),
        ) {
            SignDocumentSidePanel(state, onAction, canShare)
        }
    }
}

/** Side panel of the expanded layout: signature list and save / share. */
@Composable
private fun SignDocumentSidePanel(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    canShare: Boolean,
) {
    val spacing = FirmoTheme.spacing
    Column(modifier = Modifier.width(SidePanelWidth).fillMaxHeight()) {
        SignaturePickerContent(
            signatures = state.signatures,
            onSignatureClick = { onAction(SignDocumentAction.OnSignaturePicked(it)) },
            onCreateClick = { onAction(SignDocumentAction.OnCreateSignatureClick) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(spacing.lg),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            if (state.selectedPlacementId != null) TransformHint()
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FirmoPillButton(
                    text = stringResource(Res.string.sign_document_save_pdf),
                    onClick = { onAction(SignDocumentAction.OnSaveClick) },
                    leadingIcon = painterResource(Res.drawable.ic_download),
                    enabled = state.canExport,
                    modifier = Modifier.weight(1f),
                )
                if (canShare) ShareButton(state = state, onAction = onAction)
            }
        }
    }
}

/** The current page with its signatures, on a tinted backdrop so the white page stands out. */
@Composable
private fun SignDocumentPage(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageInfo = state.currentPageInfo ?: return
    // A new page (or document) starts fitted.
    val zoomState = rememberPdfPageZoomState(key = state.document to state.currentPage)
    val currentOnAction by rememberUpdatedState(onAction)
    LaunchedEffect(zoomState) {
        snapshotFlow { zoomState.zoom to zoomState.visibleCenter }
            .distinctUntilChanged()
            .collect { (zoom, center) ->
                currentOnAction(SignDocumentAction.OnPageViewportChange(zoom, center.x, center.y))
            }
    }
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center,
    ) {
        PdfPageView(
            // An image of another page would flash under this page's signatures: wait instead.
            pageImage = state.pageImage.takeIf { state.renderedPage == state.currentPage },
            pageInfo = pageInfo,
            placements = state.currentPagePlacements,
            selectedPlacementId = state.selectedPlacementId,
            pageDescription = stringResource(Res.string.sign_document_page_description, state.currentPage + 1),
            onPlacementSelect = { onAction(SignDocumentAction.OnPlacementSelect(it)) },
            onPlacementTransform = { id, panX, panY, zoom, rotation ->
                onAction(SignDocumentAction.OnPlacementTransform(id, panX, panY, zoom, rotation))
            },
            onPlacementDelete = { onAction(SignDocumentAction.OnPlacementDelete(it)) },
            modifier = Modifier.fillMaxSize(),
            pagePadding = FirmoTheme.spacing.md,
            zoomState = zoomState,
        )
    }
}

/** "Page X of Y" between previous / next buttons. */
@Composable
private fun PageNavigator(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val document = state.document ?: return
    val spacing = FirmoTheme.spacing
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FirmoSmallIconButton(
            icon = painterResource(Res.drawable.ic_chevron_left),
            contentDescription = stringResource(Res.string.sign_document_previous_page),
            onClick = { if (state.canGoToPreviousPage) onAction(SignDocumentAction.OnPreviousPageClick) },
            contentColor = pageButtonColor(state.canGoToPreviousPage),
        )
        Text(
            text = stringResource(Res.string.sign_document_page, state.currentPage + 1, document.pageCount),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FirmoSmallIconButton(
            icon = painterResource(Res.drawable.ic_chevron_right),
            contentDescription = stringResource(Res.string.sign_document_next_page),
            onClick = { if (state.canGoToNextPage) onAction(SignDocumentAction.OnNextPageClick) },
            contentColor = pageButtonColor(state.canGoToNextPage),
        )
    }
}

@Composable
private fun pageButtonColor(enabled: Boolean) =
    if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)

@Composable
private fun ShareButton(state: SignDocumentState, onAction: (SignDocumentAction) -> Unit) {
    FirmoSmallIconButton(
        icon = painterResource(Res.drawable.ic_share),
        contentDescription = stringResource(Res.string.sign_document_share),
        onClick = { if (state.canExport) onAction(SignDocumentAction.OnShareClick) },
        size = 44.dp,
        iconSize = 20.dp,
        contentColor = pageButtonColor(state.canExport),
    )
}

@Composable
private fun TransformHint(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.sign_document_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Picks the PDF among dropped files; any other file still goes through, so the user is told it is not a valid PDF. */
private fun List<PlatformFile>.preferPdf(): PlatformFile =
    firstOrNull { it.extension.equals("pdf", ignoreCase = true) } ?: first()

private fun PlatformFile.toPdfSource() = PdfSource(
    name = name,
    sizeBytes = runCatching { size() }.getOrDefault(0L),
    readBytes = { readBytes() },
)

/**
 * Empty state, which on desktop is also a drop area: dragging a PDF from the file manager onto it
 * opens the document, with the area highlighted while the file hovers over it.
 */
@Composable
private fun SignDocumentDropArea(
    onAction: (SignDocumentAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isDropHovered by remember { mutableStateOf(false) }
    val dropTarget = rememberFileDropTarget(
        onHoverChange = { isDropHovered = it },
        onDrop = { files -> onAction(SignDocumentAction.OnDocumentPicked(files.preferPdf().toPdfSource())) },
    )
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .then(dropTarget ?: Modifier)
            .then(
                if (isDropHovered) {
                    Modifier
                        .background(scheme.primaryContainer.copy(alpha = 0.35f), shape)
                        .border(2.dp, scheme.primary, shape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        SignDocumentEmpty(
            onPickClick = { onAction(SignDocumentAction.OnPickDocumentClick) },
            showDropHint = dropTarget != null,
            isDropHovered = isDropHovered,
        )
    }
}

/**
 * @param showDropHint whether to mention that a PDF can be dropped (platforms with file drop).
 * @param isDropHovered a file is being dragged over the area: invite the user to release it.
 */
@Composable
private fun SignDocumentEmpty(
    onPickClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDropHint: Boolean = false,
    isDropHovered: Boolean = false,
) {
    val spacing = FirmoTheme.spacing
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.widthIn(max = 340.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        FirmoIconCircle(
            icon = painterResource(if (isDropHovered) Res.drawable.ic_folder_open else Res.drawable.ic_edit_document),
            containerColor = if (isDropHovered) scheme.primaryContainer else scheme.surfaceContainer,
            contentColor = if (isDropHovered) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
            size = 64.dp,
            iconSize = 30.dp,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = stringResource(
                    if (isDropHovered) Res.string.sign_document_drop_release else Res.string.sign_document_empty_title,
                ),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.sign_document_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (showDropHint) {
                Text(
                    text = stringResource(Res.string.sign_document_drop_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_pick),
            onClick = onPickClick,
            leadingIcon = painterResource(Res.drawable.ic_folder_open),
        )
    }
}

/** "245 KB" / "1.3 MB" with the current language's digits and decimal separator ("1,3 MB"…). */
@Composable
private fun formatFileSize(bytes: Long): String {
    val formatter = rememberLocalizedFormatter()
    val kb = bytes / 1024
    return if (kb < 1024) {
        stringResource(Res.string.file_size_kb, formatter.decimal(maxOf(kb, 1L).toDouble(), 0))
    } else {
        stringResource(Res.string.file_size_mb, formatter.decimal(bytes / (1024.0 * 1024.0), 1))
    }
}

private val PreviewDocument = LoadedDocument(
    name = "contrato_alquiler.pdf",
    sizeBytes = 245_000,
    pages = List(4) { A4PageInfo },
)

private val PreviewState = SignDocumentState(
    document = PreviewDocument,
    pageImage = blankPageImage(),
    renderedPage = 0,
    placements = listOf(
        PlacedSignature(
            id = "placement-0",
            signatureId = 1L,
            strokes = SignaturePreviewData.signatures.first().strokes,
            pageIndex = 0,
            centerX = 0.68f,
            centerY = 0.82f,
            widthFraction = 0.4f,
            rotationDegrees = -4f,
        ),
    ),
    selectedPlacementId = "placement-0",
    signatures = SignaturePreviewData.signatures,
    hasUnsavedChanges = true,
)

@Preview
@Composable
private fun SignDocumentScreenLightPreview() {
    FirmoTheme(darkTheme = false) { SignDocumentScreen(state = PreviewState, onAction = {}) }
}

@Preview
@Composable
private fun SignDocumentScreenDarkPreview() {
    FirmoTheme(darkTheme = true) { SignDocumentScreen(state = PreviewState, onAction = {}) }
}

@FormFactorPreviews
@Composable
private fun SignDocumentScreenFormFactorsPreview() {
    FirmoTheme(darkTheme = false) { SignDocumentScreen(state = PreviewState, onAction = {}) }
}

@Preview
@Composable
private fun SignDocumentScreenSavingPreview() {
    FirmoTheme(darkTheme = false) {
        SignDocumentScreen(state = PreviewState.copy(isSaving = true, selectedPlacementId = null), onAction = {})
    }
}

@Preview
@Composable
private fun SignDocumentScreenSavedPreview() {
    FirmoTheme(darkTheme = false) {
        SignDocumentScreen(
            state = PreviewState.copy(isSavedDialogOpen = true, hasUnsavedChanges = false, selectedPlacementId = null),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun SignDocumentScreenSaveFailedPreview() {
    FirmoTheme(darkTheme = false) {
        SignDocumentScreen(state = PreviewState.copy(error = SignDocumentError.SaveFailed), onAction = {})
    }
}

@Preview
@Composable
private fun SignDocumentScreenEmptyPreview() {
    FirmoTheme(darkTheme = false) { SignDocumentScreen(state = SignDocumentState(), onAction = {}) }
}
