package com.marcosanz.firmo.ui.extensions

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val defaultFadeHeight = 12.dp
/**
 * Añade un efecto de difuminado (fading edge) en la parte superior e inferior.
 */
fun Modifier.fadingEdge(
    topFadeHeight: Dp = defaultFadeHeight,
    bottomFadeHeight: Dp = defaultFadeHeight,
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val topFadeHeightPx = topFadeHeight.toPx()
        val bottomFadeHeightPx = bottomFadeHeight.toPx()

        if (topFadeHeightPx > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startY = 0f,
                    endY = topFadeHeightPx
                ),
                blendMode = BlendMode.DstIn
            )
        }

        if (bottomFadeHeightPx > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    startY = size.height - bottomFadeHeightPx,
                    endY = size.height
                ),
                blendMode = BlendMode.DstIn
            )
        }
    }