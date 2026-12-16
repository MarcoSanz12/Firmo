package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * Blocking progress dialog: dims the app and ignores taps outside and back until the caller
 * removes it from the composition.
 */
@Composable
fun FirmoLoadingDialog(message: String) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        FirmoLoadingDialogContent(message = message)
    }
}

/** Dialog surface, split from [FirmoLoadingDialog] so it can be previewed inline. */
@Composable
private fun FirmoLoadingDialogContent(message: String, modifier: Modifier = Modifier) {
    val spacing = FirmoTheme.spacing
    Surface(
        modifier = modifier.widthIn(max = 384.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .padding(spacing.lg)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Preview
@Composable
private fun FirmoLoadingDialogLightPreview() {
    FirmoTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceDim) {
            FirmoLoadingDialogContent("Guardando documento firmado…", Modifier.padding(16.dp))
        }
    }
}

@Preview
@Composable
private fun FirmoLoadingDialogDarkPreview() {
    FirmoTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surfaceDim) {
            FirmoLoadingDialogContent("Guardando documento firmado…", Modifier.padding(16.dp))
        }
    }
}
