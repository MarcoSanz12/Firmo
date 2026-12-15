package com.marcosanz.firmo.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoMotion
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * Slightly shrinks the element while it is pressed (the design's `active:scale-*`).
 *
 * @param interactionSource the same source passed to the clickable element.
 * @param pressedScale scale applied while pressed.
 */
@Composable
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.98f,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = FirmoMotion.STATE_CHANGE),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Preview
@Composable
private fun PressScalePreview() {
    FirmoTheme {
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(96.dp)
                .pressScale(interactionSource, pressedScale = 0.9f)
                .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large)
                .clickable(interactionSource = interactionSource, indication = null) {},
        )
    }
}
