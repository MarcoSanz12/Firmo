package com.marcosanz.firmo.feature.f01_sign_document

import androidx.compose.foundation.background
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
import com.marcosanz.firmo.core.pdf.A4PageInfo
import com.marcosanz.firmo.core.pdf.blankPageImage
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_cancel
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
import com.marcosanz.firmo.ui.components.FirmoAlertDialog
import com.marcosanz.firmo.ui.components.FirmoButtonSize
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.components.FirmoIconCircle
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.components.PdfPageView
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
    onNavigateToDrawSignature: () -> Unit,
    viewModel: SignDocumentViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val shareFile = rememberFileShareLauncher()

    // Signed bytes waiting for the user to choose where to save them.
    var pendingSave by remember { mutableStateOf<ByteArray?>(null) }

    val pickerLauncher = rememberFilePickerLauncher(type = FileKitType.File("pdf")) { file ->
        if (file == null) return@rememberFilePickerLauncher
        val source = PdfSource(
            name = file.name,
            sizeBytes = runCatching { file.size() }.getOrDefault(0L),
            readBytes = { file.readBytes() },
        )
        viewModel.onAction(SignDocumentAction.OnDocumentPicked(source))
    }

    val saverLauncher = rememberFileSaverLauncher(
        dialogSettings = FileKitDialogSettings.createDefault(),
    ) { file ->
        val bytes = pendingSave
        pendingSave = null
        if (file == null || bytes == null) return@rememberFileSaverLauncher
        scope.launch {
            writeExported(file, bytes, viewModel::onAction)
        }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            SignDocumentEvent.PickDocument -> pickerLauncher.launch()
            is SignDocumentEvent.SaveFile -> {
                pendingSave = event.bytes
                saverLauncher.launch(
                    suggestedName = event.fileName.removeSuffix(".pdf"),
                    defaultExtension = "pdf",
                )
            }

            is SignDocumentEvent.ShareFile -> scope.launch {
                val file = PlatformFile(FileKit.cacheDir, event.fileName)
                if (writeExported(file, event.bytes, viewModel::onAction)) shareFile?.invoke(file)
            }

            SignDocumentEvent.NavigateToDrawSignature -> onNavigateToDrawSignature()
            SignDocumentEvent.NavigateBack -> onNavigateBack()
        }
    }

    SignDocumentScreen(
        state = state,
        onAction = viewModel::onAction,
        canShare = shareFile != null,
    )
}

/** Writes [bytes] to [file] and reports the outcome; returns whether it succeeded. */
private suspend fun writeExported(
    file: PlatformFile,
    bytes: ByteArray,
    onAction: (SignDocumentAction) -> Unit,
): Boolean = try {
    file.write(bytes)
    onAction(SignDocumentAction.OnExported)
    true
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    onAction(SignDocumentAction.OnExportFailed)
    false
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

                        document == null -> SignDocumentEmpty(
                            onPickClick = { onAction(SignDocumentAction.OnPickDocumentClick) },
                            modifier = Modifier.align(Alignment.Center).padding(pageMargin),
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

        state.error?.let { error ->
            FirmoAlertDialog(
                title = stringResource(Res.string.sign_document_error_title),
                message = stringResource(
                    when (error) {
                        SignDocumentError.InvalidPdf -> Res.string.sign_document_error_invalid_pdf
                        SignDocumentError.SaveFailed -> Res.string.sign_document_error_save_failed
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
    val spacing = FirmoTheme.spacing
    Column(modifier = Modifier.fillMaxSize()) {
        PageNavigator(state = state, onAction = onAction, modifier = Modifier.padding(horizontal = pageMargin))
        SignDocumentPage(
            state = state,
            onAction = onAction,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        if (state.selectedPlacementId != null) {
            TransformHint(modifier = Modifier.padding(horizontal = pageMargin, vertical = spacing.sm))
        }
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
}

@Composable
private fun SignDocumentExpandedContent(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    canShare: Boolean,
) {
    val spacing = FirmoTheme.spacing
    Row(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            PageNavigator(state = state, onAction = onAction, modifier = Modifier.padding(horizontal = spacing.xl))
            SignDocumentPage(
                state = state,
                onAction = onAction,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
}

/** The current page with its signatures, on a tinted backdrop so the white page stands out. */
@Composable
private fun SignDocumentPage(
    state: SignDocumentState,
    onAction: (SignDocumentAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageInfo = state.currentPageInfo ?: return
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
            modifier = Modifier.fillMaxSize().padding(FirmoTheme.spacing.md),
        )
        if (state.isSaving) CircularProgressIndicator()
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

@Composable
private fun SignDocumentEmpty(
    onPickClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.widthIn(max = 340.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        FirmoIconCircle(
            icon = painterResource(Res.drawable.ic_edit_document),
            containerColor = scheme.surfaceContainer,
            contentColor = scheme.onSurfaceVariant,
            size = 64.dp,
            iconSize = 30.dp,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = stringResource(Res.string.sign_document_empty_title),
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
        }
        FirmoPillButton(
            text = stringResource(Res.string.sign_document_pick),
            onClick = onPickClick,
            leadingIcon = painterResource(Res.drawable.ic_folder_open),
        )
    }
}

/** "245 KB" / "1,3 MB" (Spanish decimal comma). */
@Composable
private fun formatFileSize(bytes: Long): String {
    val kb = bytes / 1024
    return if (kb < 1024) {
        stringResource(Res.string.file_size_kb, maxOf(kb, 1L).toString())
    } else {
        val tenthsOfMb = (bytes * 10 + 512 * 1024) / (1024 * 1024)
        stringResource(Res.string.file_size_mb, "${tenthsOfMb / 10},${tenthsOfMb % 10}")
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
private fun SignDocumentScreenEmptyPreview() {
    FirmoTheme(darkTheme = false) { SignDocumentScreen(state = SignDocumentState(), onAction = {}) }
}
