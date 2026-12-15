package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * Confirmation dialog (the design's `modal-alert`).
 *
 * @param dismissText label of the dismiss button; `null` for a single-button (informative) dialog.
 * @param confirmVariant use [FirmoButtonVariant.Destructive] for irreversible actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirmoAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmVariant: FirmoButtonVariant = FirmoButtonVariant.Primary,
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        FirmoAlertDialogContent(
            title = title,
            message = message,
            confirmText = confirmText,
            dismissText = dismissText,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            confirmVariant = confirmVariant,
        )
    }
}

/** Dialog surface, split from [FirmoAlertDialog] so it can be previewed inline. */
@Composable
private fun FirmoAlertDialogContent(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmVariant: FirmoButtonVariant,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(
        modifier = modifier.widthIn(max = 384.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.padding(spacing.lg)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.sm, bottom = spacing.lg),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.End),
            ) {
                if (dismissText != null) {
                    FirmoPillButton(text = dismissText, onClick = onDismiss, variant = FirmoButtonVariant.Neutral)
                }
                FirmoPillButton(text = confirmText, onClick = onConfirm, variant = confirmVariant)
            }
        }
    }
}

@Composable
private fun FirmoAlertDialogPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceDim) {
        FirmoAlertDialogContent(
            title = "¿Eliminar firma?",
            message = "Esta firma se borrará de tu dispositivo de forma permanente.",
            confirmText = "Eliminar",
            dismissText = "Cancelar",
            onConfirm = {},
            onDismiss = {},
            confirmVariant = FirmoButtonVariant.Destructive,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun FirmoAlertDialogLightPreview() {
    FirmoTheme(darkTheme = false) { FirmoAlertDialogPreviewContent() }
}

@Preview
@Composable
private fun FirmoAlertDialogDarkPreview() {
    FirmoTheme(darkTheme = true) { FirmoAlertDialogPreviewContent() }
}
