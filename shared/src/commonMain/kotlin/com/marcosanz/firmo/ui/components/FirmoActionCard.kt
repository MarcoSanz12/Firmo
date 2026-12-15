package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_arrow_forward
import com.marcosanz.firmo.resources.ic_edit_document
import com.marcosanz.firmo.resources.ic_gesture
import org.jetbrains.compose.resources.painterResource

enum class FirmoActionCardVariant {
    /** Primary-colored background (black in light theme, white in dark theme). Main action. */
    Primary,

    /** Tonal background with a hairline border. Secondary action. */
    Secondary,
}

/**
 * Clickable card with an icon, title, subtitle and trailing arrow (the design's `card-interactive`).
 *
 * @param variant visual emphasis of the card.
 * @param iconCircleSize diameter of the leading icon circle.
 * @param iconSize size of the leading icon.
 */
@Composable
fun FirmoActionCard(
    title: String,
    subtitle: String,
    icon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: FirmoActionCardVariant = FirmoActionCardVariant.Primary,
    iconCircleSize: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    val colors = actionCardColors(variant)
    val interactionSource = remember { MutableInteractionSource() }
    val spacing = FirmoTheme.spacing

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource),
        shape = MaterialTheme.shapes.large,
        color = colors.container,
        contentColor = colors.content,
        border = colors.border,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FirmoIconCircle(
                icon = icon,
                containerColor = colors.iconContainer,
                contentColor = colors.content,
                size = iconCircleSize,
                iconSize = iconSize,
                border = colors.iconBorder,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryContent,
                )
            }
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = colors.secondaryContent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private data class ActionCardColors(
    val container: Color,
    val content: Color,
    val secondaryContent: Color,
    val iconContainer: Color,
    val border: BorderStroke?,
    val iconBorder: BorderStroke?,
)

@Composable
private fun actionCardColors(variant: FirmoActionCardVariant): ActionCardColors {
    val scheme = MaterialTheme.colorScheme
    return when (variant) {
        FirmoActionCardVariant.Primary -> ActionCardColors(
            container = scheme.primary,
            content = scheme.onPrimary,
            secondaryContent = scheme.onPrimary.copy(alpha = 0.8f),
            iconContainer = scheme.onPrimary.copy(alpha = 0.12f),
            border = null,
            iconBorder = null,
        )

        FirmoActionCardVariant.Secondary -> {
            val hairline = BorderStroke(1.dp, scheme.outlineVariant)
            ActionCardColors(
                container = scheme.surfaceContainerLow,
                content = scheme.onSurface,
                secondaryContent = scheme.onSurfaceVariant,
                iconContainer = scheme.surfaceContainer,
                border = hairline,
                iconBorder = hairline,
            )
        }
    }
}

@Composable
private fun FirmoActionCardPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FirmoActionCard(
                title = "Firmar documento",
                subtitle = "Elige un PDF del dispositivo",
                icon = painterResource(Res.drawable.ic_edit_document),
                onClick = {},
                variant = FirmoActionCardVariant.Primary,
            )
            FirmoActionCard(
                title = "Mis firmas",
                subtitle = "Ver firmas guardadas (4)",
                icon = painterResource(Res.drawable.ic_gesture),
                onClick = {},
                variant = FirmoActionCardVariant.Secondary,
            )
        }
    }
}

@Preview
@Composable
private fun FirmoActionCardLightPreview() {
    FirmoTheme(darkTheme = false) { FirmoActionCardPreviewContent() }
}

@Preview
@Composable
private fun FirmoActionCardDarkPreview() {
    FirmoTheme(darkTheme = true) { FirmoActionCardPreviewContent() }
}
