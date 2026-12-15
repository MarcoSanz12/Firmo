package com.marcosanz.firmo.feature.f02_my_signatures

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_cancel
import com.marcosanz.firmo.resources.action_delete
import com.marcosanz.firmo.resources.delete_signatures_message
import com.marcosanz.firmo.resources.delete_signatures_title
import com.marcosanz.firmo.resources.ic_add
import com.marcosanz.firmo.resources.ic_close
import com.marcosanz.firmo.resources.ic_delete_sweep
import com.marcosanz.firmo.resources.ic_gesture
import com.marcosanz.firmo.resources.ic_star
import com.marcosanz.firmo.resources.ic_star_outline
import com.marcosanz.firmo.resources.my_signatures_back_description
import com.marcosanz.firmo.resources.my_signatures_clear_selection
import com.marcosanz.firmo.resources.my_signatures_delete_selected
import com.marcosanz.firmo.resources.my_signatures_empty_action
import com.marcosanz.firmo.resources.my_signatures_empty_message
import com.marcosanz.firmo.resources.my_signatures_empty_title
import com.marcosanz.firmo.resources.my_signatures_favorite_selected
import com.marcosanz.firmo.resources.my_signatures_hint
import com.marcosanz.firmo.resources.my_signatures_new
import com.marcosanz.firmo.resources.my_signatures_selected_count
import com.marcosanz.firmo.resources.my_signatures_title
import com.marcosanz.firmo.resources.signature_select
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.ui.components.FirmoAlertDialog
import com.marcosanz.firmo.ui.components.FirmoButtonSize
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.components.FirmoIconCircle
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.preview.FormFactorPreviews
import com.marcosanz.firmo.ui.signature.SignatureCard
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Wires [MySignaturesViewModel] to [MySignaturesScreen] and forwards navigation events. */
@Composable
fun MySignaturesScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToDrawSignature: () -> Unit,
    onNavigateToEditSignature: (signatureId: Long) -> Unit,
    viewModel: MySignaturesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            MySignaturesEvent.NavigateBack -> onNavigateBack()
            MySignaturesEvent.NavigateToDrawSignature -> onNavigateToDrawSignature()
            is MySignaturesEvent.NavigateToEditSignature -> onNavigateToEditSignature(event.signatureId)
        }
    }

    MySignaturesScreen(state = state, onAction = viewModel::onAction)
}

/** Minimum width of a signature card; the list fits as many columns as this allows. */
private val SignatureCardMinWidth = 300.dp

/**
 * Stateless "My signatures" screen: header with "New", a hint and the signature list
 * (one column in portrait, adaptive columns in wide landscape), an empty state and the delete
 * confirmation.
 *
 * Tapping a signature opens the editor; long-pressing starts a multiple selection, where the
 * header shows the selected count and the bulk favorite / delete actions. Back (header or
 * system) leaves the selection before leaving the screen.
 */
@Composable
fun MySignaturesScreen(
    state: MySignaturesState,
    onAction: (MySignaturesAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AdaptiveBoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            val expanded = this.expanded
            val pageMargin = if (expanded) spacing.xl else spacing.pageMargin

            Column(modifier = Modifier.fillMaxSize()) {
                if (state.isSelectionMode) {
                    MySignaturesSelectionHeader(
                        selectedCount = state.selectedIds.size,
                        allSelectedAreFavorite = state.selectedSignaturesAreAllFavorite,
                        onAction = onAction,
                        horizontalPadding = pageMargin,
                    )
                } else {
                    FirmoHeader(
                        title = stringResource(Res.string.my_signatures_title),
                        onBack = { onAction(MySignaturesAction.OnBackClick) },
                        backDescription = stringResource(Res.string.my_signatures_back_description),
                        horizontalPadding = pageMargin,
                    ) {
                        FirmoPillButton(
                            text = stringResource(Res.string.my_signatures_new),
                            onClick = { onAction(MySignaturesAction.OnNewSignatureClick) },
                            variant = FirmoButtonVariant.Tonal,
                            size = FirmoButtonSize.Small,
                            leadingIcon = painterResource(Res.drawable.ic_add),
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when {
                        state.isLoading -> Unit
                        state.isEmpty -> MySignaturesEmpty(
                            onCreateClick = { onAction(MySignaturesAction.OnNewSignatureClick) },
                            modifier = Modifier.align(Alignment.Center).padding(pageMargin),
                        )

                        else -> MySignaturesList(
                            state = state,
                            onAction = onAction,
                            contentPadding = PaddingValues(
                                horizontal = pageMargin,
                                vertical = spacing.lg
                            ),
                            modifier = Modifier.widthIn(max = if (expanded) 1024.dp else 448.dp),
                        )
                    }
                }
            }
        }

        // System back leaves the selection mode instead of the screen.
        NavigationBackHandler(
            state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
            isBackEnabled = state.isSelectionMode,
            onBackCompleted = { onAction(MySignaturesAction.OnClearSelection) },
        )

        val pendingCount = state.pendingDeletionIds.size
        if (pendingCount > 0) {
            FirmoAlertDialog(
                title = pluralStringResource(Res.plurals.delete_signatures_title, pendingCount, pendingCount),
                message = pluralStringResource(Res.plurals.delete_signatures_message, pendingCount),
                confirmText = stringResource(Res.string.action_delete),
                dismissText = stringResource(Res.string.action_cancel),
                onConfirm = { onAction(MySignaturesAction.OnConfirmDelete) },
                onDismiss = { onAction(MySignaturesAction.OnDismissDelete) },
                confirmVariant = FirmoButtonVariant.Destructive,
            )
        }
    }
}

@Composable
private fun MySignaturesList(
    state: MySignaturesState,
    onAction: (MySignaturesAction) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    LazyVerticalGrid(
        columns = GridCells.Adaptive(SignatureCardMinWidth),
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item(key = "hint", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(Res.string.my_signatures_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(items = state.signatures, key = { it.id }) { signature ->
            SignatureCard(
                signature = signature,
                onClick = { onAction(MySignaturesAction.OnSignatureClick(signature.id)) },
                onLongClick = { onAction(MySignaturesAction.OnSignatureLongClick(signature.id)) },
                onLongClickLabel = stringResource(Res.string.signature_select),
                selectionMode = state.isSelectionMode,
                selected = signature.id in state.selectedIds,
                onDeleteClick = { onAction(MySignaturesAction.OnDeleteClick(signature.id)) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

/** Header shown while signatures are selected: close, count and the bulk actions. */
@Composable
private fun MySignaturesSelectionHeader(
    selectedCount: Int,
    allSelectedAreFavorite: Boolean,
    onAction: (MySignaturesAction) -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    FirmoHeader(
        title = pluralStringResource(Res.plurals.my_signatures_selected_count, selectedCount, selectedCount),
        onBack = { onAction(MySignaturesAction.OnClearSelection) },
        backDescription = stringResource(Res.string.my_signatures_clear_selection),
        backIcon = painterResource(Res.drawable.ic_close),
        horizontalPadding = horizontalPadding,
        modifier = modifier,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            FirmoSmallIconButton(
                icon = if (allSelectedAreFavorite)
                    painterResource(Res.drawable.ic_star_outline)
                else
                    painterResource(Res.drawable.ic_star),
                contentDescription = stringResource(Res.string.my_signatures_favorite_selected),
                onClick = { onAction(MySignaturesAction.OnFavoriteSelectedClick) },
                contentColor =
                    if (allSelectedAreFavorite)
                        FirmoTheme.colors.favoriteDisableBorder
                    else
                        FirmoTheme.colors.favoriteBorder,
            )
            FirmoSmallIconButton(
                icon = painterResource(Res.drawable.ic_delete_sweep),
                contentDescription = stringResource(Res.string.my_signatures_delete_selected),
                onClick = { onAction(MySignaturesAction.OnDeleteSelectedClick) },
                contentColor = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun MySignaturesEmpty(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.widthIn(max = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        FirmoIconCircle(
            icon = painterResource(Res.drawable.ic_gesture),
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
                text = stringResource(Res.string.my_signatures_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.my_signatures_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        FirmoPillButton(
            text = stringResource(Res.string.my_signatures_empty_action),
            onClick = onCreateClick,
            leadingIcon = painterResource(Res.drawable.ic_add),
        )
    }
}

private val PreviewState =
    MySignaturesState(signatures = SignaturePreviewData.signatures, isLoading = false)

@Preview
@Composable
private fun MySignaturesScreenLightPreview() {
    FirmoTheme(darkTheme = false) { MySignaturesScreen(state = PreviewState, onAction = {}) }
}

@Preview
@Composable
private fun MySignaturesScreenDarkPreview() {
    FirmoTheme(darkTheme = true) { MySignaturesScreen(state = PreviewState, onAction = {}) }
}

@FormFactorPreviews
@Composable
private fun MySignaturesScreenFormFactorsPreview() {
    FirmoTheme(darkTheme = false) { MySignaturesScreen(state = PreviewState, onAction = {}) }
}

@Preview
@Composable
private fun MySignaturesScreenSelectionPreview() {
    FirmoTheme(darkTheme = false) {
        MySignaturesScreen(state = PreviewState.copy(selectedIds = setOf(1L, 3L)), onAction = {})
    }
}

@Preview
@Composable
private fun MySignaturesScreenEmptyPreview() {
    FirmoTheme(darkTheme = false) {
        MySignaturesScreen(state = MySignaturesState(isLoading = false), onAction = {})
    }
}
