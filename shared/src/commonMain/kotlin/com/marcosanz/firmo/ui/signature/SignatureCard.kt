package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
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
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.components.pressScale
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_delete_outline
import com.marcosanz.firmo.resources.signature_delete_description
import com.marcosanz.firmo.resources.signature_deselect
import com.marcosanz.firmo.resources.signature_edit
import com.marcosanz.firmo.resources.signature_preview_description
import com.marcosanz.firmo.resources.signature_select
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Saved signature row: thumbnail, name, favorite badge, usage date and optional delete button.
 * Favorites are highlighted with the amber accent; selected cards with the primary color.
 *
 * @param onClick action of tapping the card (open the editor in "My signatures", or toggle the
 *   selection while [selectionMode] is on).
 * @param onClickLabel accessibility label of [onClick]; defaults to "edit" or to the selection
 *   toggle label in [selectionMode].
 * @param onLongClick action of long-pressing the card (start a multiple selection), if any.
 * @param selectionMode shows a checkbox instead of the delete button.
 * @param selected whether the card is checked; only used in [selectionMode].
 * @param onDeleteClick shows the delete button (outside [selectionMode]) when not `null`.
 */
@Composable
fun SignatureCard(
    signature: Signature,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onDeleteClick: (() -> Unit)? = null,
) {
    val spacing = FirmoTheme.spacing
    val colors = signatureCardColors(isFavorite = signature.isFavorite, isSelected = selectionMode && selected)
    val name = signature.displayName()
    val shape = MaterialTheme.shapes.medium
    val interactionSource = remember { MutableInteractionSource() }
    val clickLabel = onClickLabel ?: stringResource(
        when {
            !selectionMode -> Res.string.signature_edit
            selected -> Res.string.signature_deselect
            else -> Res.string.signature_select
        },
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
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClickLabel = clickLabel,
                    role = if (selectionMode) Role.Checkbox else Role.Button,
                    onLongClickLabel = onLongClickLabel,
                    onLongClick = onLongClick,
                    onClick = onClick,
                )
                .then(
                    if (selectionMode) Modifier.semantics { this.selected = selected } else Modifier,
                )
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
                        // Long names shrink a little before being ellipsized.
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = NameMinFontSize,
                            maxFontSize = MaterialTheme.typography.titleMedium.fontSize,
                            stepSize = 0.5.sp,
                        ),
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
                    if (selectionMode) {
                        // Visual only: the whole card toggles the selection.
                        Checkbox(
                            checked = selected,
                            onCheckedChange = null,
                            modifier = Modifier.size(32.dp),
                        )
                    } else if (onDeleteClick != null) {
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

/** Smallest size the signature name can shrink to (Firmo's titleMedium is 17sp). */
private val NameMinFontSize = 12.sp

private data class SignatureCardColors(
    val container: Color,
    val border: BorderStroke,
    val thumbnailContainer: Color,
    val thumbnailBorder: Color,
)

@Composable
private fun signatureCardColors(isFavorite: Boolean, isSelected: Boolean): SignatureCardColors {
    val scheme = MaterialTheme.colorScheme
    val extra = FirmoTheme.colors
    val isDark = scheme.surface.luminance() < 0.5f
    return if (isSelected) {
        SignatureCardColors(
            container = scheme.secondaryContainer,
            border = BorderStroke(2.dp, scheme.primary),
            thumbnailContainer = if (isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest,
            thumbnailBorder = scheme.primary,
        )
    } else if (isFavorite) {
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

@Composable
private fun SignatureCardSelectionPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SignaturePreviewData.signatures.forEachIndexed { index, signature ->
                SignatureCard(
                    signature = signature,
                    onClick = {},
                    selectionMode = true,
                    selected = index != 1,
                )
            }
        }
    }
}

@Preview
@Composable
private fun SignatureCardLongNamePreview() {
    FirmoTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val base = SignaturePreviewData.signatures.last()
                listOf(
                    "Firma corta",
                    "Firma para contratos de trabajo",
                    "Firma oficial para contratos y documentos legales",
                ).forEach { name ->
                    SignatureCard(signature = base.copy(name = name), onClick = {}, onDeleteClick = {})
                }
            }
        }
    }
}

@Preview
@Composable
private fun SignatureCardSelectionPreview() {
    FirmoTheme(darkTheme = false) { SignatureCardSelectionPreviewContent() }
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
