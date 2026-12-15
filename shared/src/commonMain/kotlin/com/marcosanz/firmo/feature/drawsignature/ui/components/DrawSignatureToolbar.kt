package com.marcosanz.firmo.feature.drawsignature.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureAction
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureState
import com.marcosanz.firmo.ui.theme.FirmoTheme

/** Ink swatches on the start side; eraser and clear-all on the end side. */
@Composable
internal fun DrawSignatureToolbar(
    state: DrawSignatureState,
    onAction: (DrawSignatureAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ColorSwatches(state = state, onAction = onAction, spacing = spacing)
        EraserClearButtons(state = state, onAction = onAction, spacing = spacing)
    }
}

@Preview
@Composable
private fun DrawSignatureToolbarPreview() {
    FirmoTheme {
        DrawSignatureToolbar(
            state = DrawSignatureState(),
            onAction = {}
        )
    }
}
