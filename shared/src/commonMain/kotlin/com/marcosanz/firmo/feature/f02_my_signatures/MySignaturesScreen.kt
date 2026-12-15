package com.marcosanz.firmo.feature.f02_my_signatures

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.ui.components.FirmoAlertDialog
import com.marcosanz.firmo.ui.components.FirmoButtonSize
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.components.FirmoIconCircle
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_cancel
import com.marcosanz.firmo.resources.action_delete
import com.marcosanz.firmo.resources.delete_signature_message
import com.marcosanz.firmo.resources.delete_signature_title
import com.marcosanz.firmo.resources.ic_add
import com.marcosanz.firmo.resources.ic_gesture
import com.marcosanz.firmo.resources.my_signatures_back_description
import com.marcosanz.firmo.resources.my_signatures_empty_action
import com.marcosanz.firmo.resources.my_signatures_empty_message
import com.marcosanz.firmo.resources.my_signatures_empty_title
import com.marcosanz.firmo.resources.my_signatures_hint
import com.marcosanz.firmo.resources.my_signatures_new
import com.marcosanz.firmo.resources.my_signatures_title
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.ui.signature.SignatureCard
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Wires [MySignaturesViewModel] to [MySignaturesScreen] and forwards navigation events. */
@Composable
fun MySignaturesScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToDrawSignature: () -> Unit,
    viewModel: MySignaturesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            MySignaturesEvent.NavigateBack -> onNavigateBack()
            MySignaturesEvent.NavigateToDrawSignature -> onNavigateToDrawSignature()
        }
    }

    MySignaturesScreen(state = state, onAction = viewModel::onAction)
}

/** Minimum width from which two columns are used in landscape. */
private val ExpandedMinWidth = 600.dp

/**
 * Stateless "My signatures" screen: header with "New", a hint and the signature list
 * (one column in portrait, two in wide landscape), an empty state and the delete confirmation.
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
                            columns = if (expanded) 2 else 1,
                            contentPadding = PaddingValues(horizontal = pageMargin, vertical = spacing.lg),
                            modifier = Modifier.widthIn(max = if (expanded) 1024.dp else 448.dp),
                        )
                    }
                }
            }
        }

        state.pendingDeletion?.let {
            FirmoAlertDialog(
                title = stringResource(Res.string.delete_signature_title),
                message = stringResource(Res.string.delete_signature_message),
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
    columns: Int,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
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
                onDeleteClick = { onAction(MySignaturesAction.OnDeleteClick(signature.id)) },
                modifier = Modifier.animateItem(),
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

private val PreviewState = MySignaturesState(signatures = SignaturePreviewData.signatures, isLoading = false)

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

@Preview(widthDp = 1024, heightDp = 640)
@Composable
private fun MySignaturesScreenLandscapePreview() {
    FirmoTheme(darkTheme = false) { MySignaturesScreen(state = PreviewState, onAction = {}) }
}

@Preview
@Composable
private fun MySignaturesScreenEmptyPreview() {
    FirmoTheme(darkTheme = false) {
        MySignaturesScreen(state = MySignaturesState(isLoading = false), onAction = {})
    }
}
