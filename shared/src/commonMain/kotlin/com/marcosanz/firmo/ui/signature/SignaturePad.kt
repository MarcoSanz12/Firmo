package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke

/**
 * Drawing surface for signatures (finger, stylus or mouse).
 *
 * The stroke being drawn is kept locally for smooth rendering; finished strokes are reported
 * through [onStrokeCompleted] and drawn back from [strokes], so the caller owns the state.
 * Coordinates are normalized by the pad width (see [SignatureStroke]).
 *
 * The drawing surface keeps a fixed [SIGNATURE_ASPECT_RATIO] and is centered inside the space
 * given by [modifier], so a signature keeps its proportions when the window is rotated or resized.
 *
 * @param isEraserActive when `true`, touches call [onErase] instead of drawing.
 * @param onErase receives each eraser movement (previous and current point; equal on touch down)
 *   and the eraser radius, all normalized by the pad width.
 * @param baselineLabel text shown under the guide line.
 */
@Composable
fun SignaturePad(
    strokes: List<SignatureStroke>,
    selectedInk: SignatureInk,
    isEraserActive: Boolean,
    onStrokeCompleted: (SignatureStroke) -> Unit,
    onErase: (from: SignaturePoint, to: SignaturePoint, radius: Float) -> Unit,
    contentDescription: String,
    baselineLabel: String,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 3.dp,
    eraserRadius: Dp = 14.dp,
) {
    val palette = signatureInkPalette()
    val scheme = MaterialTheme.colorScheme
    val currentPoints = remember { mutableStateListOf<Offset>() }
    var eraserPosition by remember { mutableStateOf<Offset?>(null) }
    val ink by rememberUpdatedState(selectedInk)
    val erasing by rememberUpdatedState(isEraserActive)
    val currentOnStrokeCompleted by rememberUpdatedState(onStrokeCompleted)
    val currentOnErase by rememberUpdatedState(onErase)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
    BoxWithConstraints(
        modifier = Modifier
            .aspectRatio(SIGNATURE_ASPECT_RATIO)
            .drawBehind {
                val radius = CornerRadius(8.dp.toPx())
                drawRoundRect(color = scheme.surfaceContainerLowest, cornerRadius = radius)
                drawRoundRect(
                    color = scheme.outline,
                    cornerRadius = radius,
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            },
    ) {
        val baselineY = maxHeight * BASELINE_POSITION
        Text(
            text = baselineLabel,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = baselineY + FirmoTheme.spacing.sm),
        )
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { this.contentDescription = contentDescription }
                .pointerInput(Unit) {
                    val strokeWidthPx = strokeWidth.toPx()
                    val eraserRadiusPx = eraserRadius.toPx()
                    awaitEachGesture {
                        val width = size.width.toFloat()
                        fun Offset.clamped() = Offset(
                            x.coerceIn(0f, width),
                            y.coerceIn(0f, size.height.toFloat()),
                        )
                        var lastErasePoint: Offset? = null
                        fun handle(position: Offset) {
                            if (erasing) {
                                val point = position.clamped()
                                currentOnErase(
                                    (lastErasePoint ?: point).toSignaturePoint(width),
                                    point.toSignaturePoint(width),
                                    eraserRadiusPx / width,
                                )
                                lastErasePoint = point
                                eraserPosition = point
                            } else {
                                currentPoints.add(position.clamped())
                            }
                        }

                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        currentPoints.clear()
                        handle(down.position)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            change.historical.forEach { handle(it.position) }
                            handle(change.position)
                            change.consume()
                            if (!change.pressed) break
                        }
                        if (!erasing && currentPoints.isNotEmpty()) {
                            currentOnStrokeCompleted(
                                SignatureStroke(
                                    points = currentPoints.map { it.toSignaturePoint(width) },
                                    ink = ink,
                                    widthFraction = strokeWidthPx / width,
                                ),
                            )
                        }
                        currentPoints.clear()
                        eraserPosition = null
                    }
                },
        ) {
            val y = size.height * BASELINE_POSITION
            drawLine(
                color = scheme.outlineVariant,
                start = Offset(size.width * 0.1f, y),
                end = Offset(size.width * 0.9f, y),
                strokeWidth = 1.dp.toPx(),
            )
            drawSignatureStrokes(strokes, palette)
            drawSignatureStroke(
                points = currentPoints.toList(),
                color = palette[ink],
                width = strokeWidth.toPx(),
            )
            eraserPosition?.let { center ->
                drawCircle(
                    color = scheme.onSurfaceVariant,
                    radius = eraserRadius.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }
    }
    }
}

/**
 * Width / height ratio of the drawing surface. Fixed so that normalized coordinates map to the
 * same shape in portrait and landscape.
 */
const val SIGNATURE_ASPECT_RATIO = 2f

/** Vertical position of the guide line, as a fraction of the pad height. */
private const val BASELINE_POSITION = 0.65f

@Composable
private fun SignaturePadPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Box(modifier = Modifier.padding(4.dp)) {
            SignaturePad(
                strokes = SignaturePreviewData.loopStrokes,
                selectedInk = SignatureInk.Default,
                isEraserActive = false,
                onStrokeCompleted = {},
                onErase = { _, _, _ -> },
                contentDescription = "Zona de dibujo",
                baselineLabel = "Línea base de firma",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 320)
@Composable
private fun SignaturePadLightPreview() {
    FirmoTheme(darkTheme = false) { SignaturePadPreviewContent() }
}

@Preview(widthDp = 360, heightDp = 320)
@Composable
private fun SignaturePadDarkPreview() {
    FirmoTheme(darkTheme = true) { SignaturePadPreviewContent() }
}
