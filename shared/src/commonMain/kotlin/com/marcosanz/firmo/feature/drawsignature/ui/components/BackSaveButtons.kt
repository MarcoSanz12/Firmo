package com.marcosanz.firmo.feature.drawsignature.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureAction
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureState
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_back
import com.marcosanz.firmo.resources.draw_signature_save
import com.marcosanz.firmo.ui.components.FirmoButtonSize
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.ui.theme.FirmoSpacing
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Back / Save bar of the draw signature screen. Only adds vertical padding; horizontal margins
 * are the caller's responsibility (via [modifier]).
 */
@Composable
internal fun BackSaveButtons(
    spacing: FirmoSpacing,
    onAction: (DrawSignatureAction) -> Unit,
    state: DrawSignatureState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1024.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FirmoPillButton(
                modifier = Modifier.widthIn(min = 100.dp),
                text = stringResource(Res.string.action_back),
                onClick = { onAction(DrawSignatureAction.OnCloseClick) },
                variant = FirmoButtonVariant.Neutral,
                size = FirmoButtonSize.Large,
            )
            FirmoPillButton(
                modifier = Modifier.widthIn(min = 200.dp),
                text = stringResource(Res.string.draw_signature_save),
                onClick = { onAction(DrawSignatureAction.OnSaveClick) },
                size = FirmoButtonSize.Large,
                enabled = state.canSave,
            )
        }
    }
}

@Preview
@Composable
private fun BackSaveButtonsEnabledPreview() {
    FirmoTheme {
        BackSaveButtons(
            spacing = FirmoTheme.spacing,
            onAction = {},
            state = DrawSignatureState(strokes = SignaturePreviewData.loopStrokes)
        )
    }
}

@Preview
@Composable
private fun BackSaveButtonsDisabledPreview() {
    FirmoTheme {
        BackSaveButtons(
            spacing = FirmoTheme.spacing,
            onAction = {},
            state = DrawSignatureState(strokes = emptyList())
        )
    }
}
