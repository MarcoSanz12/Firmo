package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoSpacing
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_add
import org.jetbrains.compose.resources.painterResource

enum class FirmoButtonVariant {
    /** Solid primary color. Main action of a screen or dialog. */
    Primary,

    /** Secondary container color with strong text, e.g. "New". */
    Tonal,

    /** Neutral container with muted text, e.g. "Cancel" or "Back". */
    Neutral,

    /** Error color, reserved for destructive confirmations. */
    Destructive,
}

enum class FirmoButtonSize {
    /** Compact chip-like button (label-md). */
    Small,

    /** Dialog buttons (label-lg). */
    Medium,

    /** Bottom bar buttons (label-lg, tall). */
    Large,
}

/**
 * Pill-shaped text button used across the app (the design's `button-primary` family).
 *
 * @param leadingIcon optional icon drawn before the text.
 */
@Composable
fun FirmoPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: FirmoButtonVariant = FirmoButtonVariant.Primary,
    size: FirmoButtonSize = FirmoButtonSize.Medium,
    leadingIcon: Painter? = null,
    enabled: Boolean = true,
) {
    val colors = pillColors(variant)
    val spacing = FirmoTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .pressScale(interactionSource, pressedScale = 0.97f),
        shape = CircleShape,
        color = colors.container,
        contentColor = colors.content,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(size.contentPadding(spacing)),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(painter = leadingIcon, contentDescription = null, modifier = Modifier.size(size.iconSize))
            }
            Text(text = text, style = size.textStyle())
        }
    }
}

private const val DISABLED_ALPHA = 0.38f

private fun FirmoButtonSize.contentPadding(spacing: FirmoSpacing): PaddingValues = when (this) {
    FirmoButtonSize.Small -> PaddingValues(horizontal = spacing.md, vertical = spacing.xs)
    FirmoButtonSize.Medium -> PaddingValues(horizontal = spacing.md, vertical = spacing.sm)
    FirmoButtonSize.Large -> PaddingValues(horizontal = spacing.lg, vertical = spacing.md)
}

private val FirmoButtonSize.iconSize: Dp
    get() = if (this == FirmoButtonSize.Small) 18.dp else 20.dp

@Composable
private fun FirmoButtonSize.textStyle(): TextStyle = when (this) {
    FirmoButtonSize.Small -> MaterialTheme.typography.labelMedium
    FirmoButtonSize.Medium, FirmoButtonSize.Large -> MaterialTheme.typography.labelLarge
}

private data class PillColors(val container: Color, val content: Color)

@Composable
private fun pillColors(variant: FirmoButtonVariant): PillColors {
    val scheme = MaterialTheme.colorScheme
    return when (variant) {
        FirmoButtonVariant.Primary -> PillColors(scheme.primary, scheme.onPrimary)
        FirmoButtonVariant.Tonal -> PillColors(scheme.secondaryContainer, scheme.onSecondaryContainer)
        FirmoButtonVariant.Neutral -> PillColors(scheme.surfaceContainer, scheme.onSurfaceVariant)
        FirmoButtonVariant.Destructive -> PillColors(scheme.error, scheme.onError)
    }
}

@Composable
private fun FirmoPillButtonPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FirmoPillButton(
                text = "Nueva",
                onClick = {},
                variant = FirmoButtonVariant.Tonal,
                size = FirmoButtonSize.Small,
                leadingIcon = painterResource(Res.drawable.ic_add),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FirmoPillButton(text = "Cancelar", onClick = {}, variant = FirmoButtonVariant.Neutral)
                FirmoPillButton(text = "Eliminar", onClick = {}, variant = FirmoButtonVariant.Destructive)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FirmoPillButton(
                    text = "Volver",
                    onClick = {},
                    variant = FirmoButtonVariant.Neutral,
                    size = FirmoButtonSize.Large,
                )
                FirmoPillButton(text = "Guardar", onClick = {}, size = FirmoButtonSize.Large)
                FirmoPillButton(text = "Off", onClick = {}, size = FirmoButtonSize.Large, enabled = false)
            }
        }
    }
}

@Preview
@Composable
private fun FirmoPillButtonLightPreview() {
    FirmoTheme(darkTheme = false) { FirmoPillButtonPreviewContent() }
}

@Preview
@Composable
private fun FirmoPillButtonDarkPreview() {
    FirmoTheme(darkTheme = true) { FirmoPillButtonPreviewContent() }
}
