package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_info
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource

/**
 * Small round icon button (the design's `button-icon`).
 *
 * The button takes [size] in the layout, but its touch area is [touchTargetSize] (48 dp by
 * default, the accessibility minimum), centered on the button and overflowing its bounds. This
 * keeps small buttons easy to hit — even on top of another clickable surface such as a card —
 * without changing how they look or how much room they take.
 *
 * @param contentDescription accessibility label; required because the button has no text.
 * @param size visual (and layout) diameter of the button.
 * @param iconSize size of the icon.
 * @param touchTargetSize size of the touch area; never smaller than [size].
 */
@Composable
fun FirmoSmallIconButton(
    icon: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    touchTargetSize: Dp = 48.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .expandedTouchTarget(size = size, touchTargetSize = touchTargetSize)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // The ripple is drawn on the visible circle only.
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .size(size)
                .pressScale(interactionSource, pressedScale = 0.95f),
            shape = CircleShape,
            color = containerColor,
            contentColor = contentColor,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .indication(interactionSource, ripple()),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
    }
}

/**
 * Reports [size] to the parent layout but measures and places the content at [touchTargetSize],
 * centered, so pointer input attached after this modifier covers the larger area.
 */
private fun Modifier.expandedTouchTarget(size: Dp, touchTargetSize: Dp): Modifier =
    layout { measurable, _ ->
        val visible = size.roundToPx()
        val target = maxOf(visible, touchTargetSize.roundToPx())
        val placeable = measurable.measure(Constraints.fixed(target, target))
        val offset = (visible - target) / 2
        layout(visible, visible) { placeable.place(offset, offset) }
    }

@Preview
@Composable
private fun FirmoSmallIconButtonPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FirmoSmallIconButton(
                icon = painterResource(Res.drawable.ic_info),
                contentDescription = "Info",
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
