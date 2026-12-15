package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_gesture
import org.jetbrains.compose.resources.painterResource

/**
 * Decorative icon inside a colored circle, used by action cards, list rows and dialogs.
 *
 * @param icon icon to draw; it is tinted with [contentColor].
 * @param size diameter of the circle.
 * @param iconSize size of the icon inside the circle.
 * @param border optional hairline border around the circle.
 */
@Composable
fun FirmoIconCircle(
    icon: Painter,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    border: BorderStroke? = null,
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Preview
@Composable
private fun FirmoIconCirclePreview() {
    FirmoTheme {
        val scheme = MaterialTheme.colorScheme
        Surface(color = scheme.surface) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                FirmoIconCircle(
                    icon = painterResource(Res.drawable.ic_gesture),
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                )
                FirmoIconCircle(
                    icon = painterResource(Res.drawable.ic_gesture),
                    containerColor = scheme.surfaceContainer,
                    contentColor = scheme.onSurface,
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                )
            }
        }
    }
}
