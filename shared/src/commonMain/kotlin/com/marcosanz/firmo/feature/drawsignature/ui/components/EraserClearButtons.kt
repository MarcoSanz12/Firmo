package com.marcosanz.firmo.feature.drawsignature.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureAction
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureState
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.draw_signature_clear
import com.marcosanz.firmo.resources.draw_signature_eraser
import com.marcosanz.firmo.resources.ic_delete_sweep
import com.marcosanz.firmo.resources.ic_ink_eraser
import com.marcosanz.firmo.ui.components.FirmoButtonSize
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.theme.FirmoSpacing
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EraserClearButtons(
    state: DrawSignatureState,
    onAction: (DrawSignatureAction) -> Unit,
    spacing: FirmoSpacing,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        FirmoPillButton(
            text = stringResource(Res.string.draw_signature_eraser),
            onClick = { onAction(DrawSignatureAction.OnEraserClick) },
            variant = if (state.isEraserActive) FirmoButtonVariant.Primary else FirmoButtonVariant.Neutral,
            size = FirmoButtonSize.Medium,
            leadingIcon = painterResource(Res.drawable.ic_ink_eraser),
            modifier = Modifier.semantics { this.selected = state.isEraserActive },
        )
        FirmoSmallIconButton(
            icon = painterResource(Res.drawable.ic_delete_sweep),
            contentDescription = stringResource(Res.string.draw_signature_clear),
            onClick = { onAction(DrawSignatureAction.OnClearClick) },
        )
    }
}

@Preview
@Composable
private fun EraserClearButtonsPreview() {
    FirmoTheme {
        EraserClearButtons(
            state = DrawSignatureState(isEraserActive = true),
            onAction = {},
            spacing = FirmoTheme.spacing
        )
    }
}
