package com.marcosanz.firmo.feature.drawsignature.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureAction
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureState
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.draw_signature_ink_colors
import com.marcosanz.firmo.ui.signature.signatureInkPalette
import com.marcosanz.firmo.ui.theme.FirmoSpacing
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ColorSwatches(
    state: DrawSignatureState,
    onAction: (DrawSignatureAction) -> Unit,
    spacing: FirmoSpacing,
    modifier: Modifier = Modifier,
) {
    val palette = signatureInkPalette()
    val inkColorsDescription = stringResource(Res.string.draw_signature_ink_colors)
    Row(
        modifier = modifier
            .selectableGroup()
            .semantics { contentDescription = inkColorsDescription },
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        SignatureInk.entries.forEach { ink ->
            InkSwatch(
                color = palette[ink] ?: androidx.compose.ui.graphics.Color.Black,
                label = stringResource(ink.labelRes()),
                selected = !state.isEraserActive && state.selectedInk == ink,
                onClick = { onAction(DrawSignatureAction.OnInkSelected(ink)) },
            )
        }
    }
}

@Preview
@Composable
private fun ColorSwatchesPreview() {
    FirmoTheme {
        ColorSwatches(
            state = DrawSignatureState(selectedInk = SignatureInk.Blue),
            onAction = {},
            spacing = FirmoTheme.spacing
        )
    }
}
