package com.marcosanz.firmo.feature.drawsignature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcosanz.firmo.core.presentation.ObserveAsEvents
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.feature.drawsignature.ui.components.BackSaveButtons
import com.marcosanz.firmo.feature.drawsignature.ui.components.ColorSwatches
import com.marcosanz.firmo.feature.drawsignature.ui.components.DrawSignatureToolbar
import com.marcosanz.firmo.feature.drawsignature.ui.components.EraserClearButtons
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.draw_signature_baseline
import com.marcosanz.firmo.resources.draw_signature_name_label
import com.marcosanz.firmo.resources.signature_default_name
import com.marcosanz.firmo.resources.draw_signature_pad_description
import com.marcosanz.firmo.resources.draw_signature_subtitle
import com.marcosanz.firmo.resources.draw_signature_title
import com.marcosanz.firmo.ui.components.AdaptiveBoxWithConstraints
import com.marcosanz.firmo.domain.usecase.SaveSignatureUseCase
import com.marcosanz.firmo.ui.components.FirmoEditableTitle
import com.marcosanz.firmo.ui.components.FirmoHeader
import com.marcosanz.firmo.ui.preview.FormFactorPreviews
import com.marcosanz.firmo.ui.signature.SignaturePad
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Wires [DrawSignatureViewModel] to [DrawSignatureScreen]. Leaves the screen when closed or
 * after the signature has been saved.
 *
 * @param signatureId signature to edit, or `null` to draw a new one.
 */
@Composable
fun DrawSignatureScreenRoot(
    signatureId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: DrawSignatureViewModel = koinViewModel { parametersOf(signatureId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            DrawSignatureEvent.NavigateBack,
            is DrawSignatureEvent.SignatureSaved,
                -> onNavigateBack()
        }
    }

    DrawSignatureScreen(state = state, onAction = viewModel::onAction)
}

/**
 * Stateless "New / Edit signature" screen: header with the editable signature name, ink/eraser
 * toolbar, drawing pad and save bar.
 *
 * The header title is the signature name: while empty it shows "New signature" (or the default
 * "Signature N" when editing), which is also the name used if the user doesn't type one.
 */
@Composable
fun DrawSignatureScreen(
    state: DrawSignatureState,
    onAction: (DrawSignatureAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        AdaptiveBoxWithConstraints {
            val expanded = this.expanded
            Column(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val signatureNumber = state.signatureNumber
                FirmoHeader(
                    title = {
                        FirmoEditableTitle(
                            value = state.name,
                            onValueChange = { onAction(DrawSignatureAction.OnNameChange(it)) },
                            placeholder = if (signatureNumber != null) {
                                stringResource(Res.string.signature_default_name, signatureNumber)
                            } else {
                                stringResource(Res.string.draw_signature_title)
                            },
                            label = stringResource(Res.string.draw_signature_name_label),
                            maxLength = SaveSignatureUseCase.MAX_NAME_LENGTH,
                        )
                    },
                    subtitle = stringResource(Res.string.draw_signature_subtitle),
                    onBack = { onAction(DrawSignatureAction.OnCloseClick) },
                ) {
                    if (expanded) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                        ) {
                            ColorSwatches(state = state, onAction = onAction, spacing = spacing)
                            EraserClearButtons(
                                state = state,
                                onAction = onAction,
                                spacing = spacing
                            )
                        }
                    }
                }

                val signaturePad = @Composable {
                    SignaturePad(
                        strokes = state.strokes,
                        selectedInk = state.selectedInk,
                        isEraserActive = state.isEraserActive,
                        onStrokeCompleted = { onAction(DrawSignatureAction.OnStrokeCompleted(it)) },
                        onErase = { from, to, radius ->
                            onAction(
                                DrawSignatureAction.OnErase(
                                    from,
                                    to,
                                    radius
                                )
                            )
                        },
                        contentDescription = stringResource(Res.string.draw_signature_pad_description),
                        baselineLabel = stringResource(Res.string.draw_signature_baseline),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }

                if (expanded) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 1024.dp)
                            .fillMaxWidth()
                            .padding(horizontal = spacing.pageMargin, vertical = spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        signaturePad()
                        BackSaveButtons(
                            spacing = spacing,
                            onAction = onAction,
                            state = state,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 1024.dp)
                            .fillMaxWidth()
                            .padding(horizontal = spacing.pageMargin, vertical = spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        DrawSignatureToolbar(state = state, onAction = onAction)
                        signaturePad()
                    }

                    BackSaveButtons(
                        spacing = spacing,
                        onAction = onAction,
                        state = state,
                        modifier = Modifier.padding(horizontal = spacing.pageMargin),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DrawSignatureScreenEmptyPreview() {
    FirmoTheme(darkTheme = false) {
        DrawSignatureScreen(
            state = DrawSignatureState(),
            onAction = {})
    }
}

@Preview
@Composable
private fun DrawSignatureScreenDrawnPreview() {
    FirmoTheme(darkTheme = true) {
        DrawSignatureScreen(
            state = DrawSignatureState(
                strokes = SignaturePreviewData.loopStrokes,
                selectedInk = SignatureInk.Blue
            ),
            onAction = {},
        )
    }
}

@FormFactorPreviews
@Composable
private fun DrawSignatureScreenFormFactorsPreview() {
    FirmoTheme(darkTheme = false) {
        DrawSignatureScreen(
            state = DrawSignatureState(
                strokes = SignaturePreviewData.loopStrokes,
                isEraserActive = true
            ),
            onAction = {},
        )
    }
}
