package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_info
import org.jetbrains.compose.resources.painterResource

/**
 * Small round icon button (the design's `button-icon`). The touch target is
 * automatically expanded to the 48 dp accessibility minimum.
 *
 * @param contentDescription accessibility label; required because the button has no text.
 * @param size visual diameter of the button.
 * @param iconSize size of the icon.
 */
@Composable
fun FirmoSmallIconButton(
    icon: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .pressScale(interactionSource, pressedScale = 0.95f),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
            )
        }
    }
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
