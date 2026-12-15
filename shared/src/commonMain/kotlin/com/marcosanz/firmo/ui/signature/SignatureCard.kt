package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.components.pressScale
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_delete_outline
import com.marcosanz.firmo.resources.signature_delete_description
import com.marcosanz.firmo.resources.signature_mark_favorite
import com.marcosanz.firmo.resources.signature_preview_description
import com.marcosanz.firmo.resources.signature_unmark_favorite
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Saved signature row: thumbnail, name, favorite badge, usage date and optional delete button.
 * The favorite signature is highlighted with the amber accent.
 *
 * @param onClick action of tapping the card (toggle favorite in "My signatures").
 * @param onClickLabel accessibility label of [onClick]; defaults to the favorite toggle label.
 * @param onDeleteClick shows the delete button when not `null`.
 */
@Composable
fun SignatureCard(
    signature: Signature,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
    onDeleteClick: (() -> Unit)? = null,
) {
    val spacing = FirmoTheme.spacing
    val colors = signatureCardColors(signature.isFavorite)
    val name = signature.displayName()
    val shape = MaterialTheme.shapes.medium
    val interactionSource = remember { MutableInteractionSource() }
    val clickLabel = onClickLabel ?: stringResource(
        if (signature.isFavorite) Res.string.signature_unmark_favorite else Res.string.signature_mark_favorite,
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.99f),
        shape = shape,
        color = colors.container,
        border = colors.border,
    ) {
        Row(
            modifier = Modifier
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClickLabel = clickLabel,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics { selected = signature.isFavorite }
                .padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 56.dp)
                    .background(colors.thumbnailContainer, MaterialTheme.shapes.extraSmall)
                    .border(1.dp, colors.thumbnailBorder, MaterialTheme.shapes.extraSmall)
                    .padding(spacing.xs),
            ) {
                SignatureThumbnail(
                    strokes = signature.strokes,
                    contentDescription = stringResource(Res.string.signature_preview_description, name),
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (signature.isFavorite) FavoriteBadge()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = signature.usageText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    if (onDeleteClick != null) {
                        FirmoSmallIconButton(
                            icon = painterResource(Res.drawable.ic_delete_outline),
                            contentDescription = stringResource(Res.string.signature_delete_description, name),
                            onClick = onDeleteClick,
                            size = 32.dp,
                            containerColor = Color.Transparent,
                        )
                    }
                }
            }
        }
    }
}

private data class SignatureCardColors(
    val container: Color,
    val border: BorderStroke,
    val thumbnailContainer: Color,
    val thumbnailBorder: Color,
)

@Composable
private fun signatureCardColors(isFavorite: Boolean): SignatureCardColors {
    val scheme = MaterialTheme.colorScheme
    val extra = FirmoTheme.colors
    val isDark = scheme.surface.luminance() < 0.5f
    return if (isFavorite) {
        SignatureCardColors(
            container = extra.favoriteContainer,
            border = BorderStroke(2.dp, extra.favoriteBorder),
            thumbnailContainer = if (isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest,
            thumbnailBorder = extra.favoriteThumbnailBorder,
        )
    } else {
        SignatureCardColors(
            container = if (isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, scheme.outlineVariant),
            thumbnailContainer = if (isDark) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
            thumbnailBorder = scheme.outlineVariant,
        )
    }
}

@Composable
private fun SignatureCardPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SignaturePreviewData.signatures.forEach { signature ->
                SignatureCard(signature = signature, onClick = {}, onDeleteClick = {})
            }
        }
    }
}

@Preview
@Composable
private fun SignatureCardLightPreview() {
    FirmoTheme(darkTheme = false) { SignatureCardPreviewContent() }
}

@Preview
@Composable
private fun SignatureCardDarkPreview() {
    FirmoTheme(darkTheme = true) { SignatureCardPreviewContent() }
}
