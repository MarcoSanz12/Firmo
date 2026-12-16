package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_check_circle
import com.marcosanz.firmo.ui.extensions.fadingEdge
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource

/**
 * Dialog with an optional icon, a title, a message and a vertical stack of full-width actions,
 * for outcomes that lead to more than two choices (e.g. "open", "share", "back to menu").
 *
 * @param iconContainerColor background of the icon circle.
 * @param iconContentColor tint of the icon.
 * @param actions buttons, stacked top to bottom with the most important first; give them
 *   `Modifier.fillMaxWidth()`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirmoActionDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    icon: Painter? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    actions: @Composable ColumnScope.() -> Unit,
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        FirmoActionDialogContent(
            title = title,
            message = message,
            icon = icon,
            iconContainerColor = iconContainerColor,
            iconContentColor = iconContentColor,
            actions = actions,
        )
    }
}

/** Dialog surface, split from [FirmoActionDialog] so it can be previewed inline. */
@Composable
private fun FirmoActionDialogContent(
    title: String,
    message: String,
    icon: Painter?,
    iconContainerColor: Color,
    iconContentColor: Color,
    actions: @Composable ColumnScope.() -> Unit,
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
        // verticalScroll (not just scrollable) also offsets the content; it goes before padding so
        // the padding scrolls with the content instead of clipping it at the edges.
        Column(
            modifier = Modifier
                .fadingEdge()
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null) {
                FirmoIconCircle(
                    icon = icon,
                    containerColor = iconContainerColor,
                    contentColor = iconContentColor,
                    size = 56.dp,
                    iconSize = 28.dp,
                    modifier = Modifier.padding(bottom = spacing.md),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = spacing.sm, bottom = spacing.lg),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                content = actions,
            )
        }
    }
}

@Composable
private fun FirmoActionDialogPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceDim) {
        FirmoActionDialogContent(
            title = "Documento firmado guardado",
            message = "El documento con tus firmas se ha guardado correctamente.",
            icon = painterResource(Res.drawable.ic_check_circle),
            iconContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            iconContentColor = MaterialTheme.colorScheme.primary,
            actions = {
                FirmoPillButton(text = "Abrir documento firmado", onClick = {}, modifier = Modifier.fillMaxWidth())
                FirmoPillButton(
                    text = "Compartir documento",
                    onClick = {},
                    variant = FirmoButtonVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(),
                )
                FirmoPillButton(
                    text = "Volver al menú principal",
                    onClick = {},
                    variant = FirmoButtonVariant.Neutral,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun FirmoActionDialogLightPreview() {
    FirmoTheme(darkTheme = false) { FirmoActionDialogPreviewContent() }
}

@Preview
@Composable
private fun FirmoActionDialogDarkPreview() {
    FirmoTheme(darkTheme = true) { FirmoActionDialogPreviewContent() }
}
