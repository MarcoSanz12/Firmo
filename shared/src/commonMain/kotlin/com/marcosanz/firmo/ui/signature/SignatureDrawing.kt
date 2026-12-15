package com.marcosanz.firmo.ui.signature

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.model.inkBounds
import com.marcosanz.firmo.domain.pdf.PdfColor
import com.marcosanz.firmo.domain.pdf.paperColor
import kotlin.math.max
import kotlin.math.min

/** Resolved colors of every [SignatureInk] for the current theme. */
@Immutable
data class SignatureInkPalette(
    val default: Color,
    val blue: Color,
    val red: Color,
) {
    operator fun get(ink: SignatureInk): Color = when (ink) {
        SignatureInk.Default -> default
        SignatureInk.Blue -> blue
        SignatureInk.Red -> red
    }
}

/** Ink colors for on-screen rendering: the default ink follows the theme (black / white). */
@Composable
fun signatureInkPalette(): SignatureInkPalette = SignatureInkPalette(
    default = MaterialTheme.colorScheme.primary,
    blue = FirmoTheme.colors.inkBlue,
    red = MaterialTheme.colorScheme.error,
)

/**
 * Ink colors on paper (a PDF page): always the light colors, whatever the app theme, so what
 * the user sees on the page matches what is written into the file.
 */
val PaperInkPalette: SignatureInkPalette = SignatureInkPalette(
    default = SignatureInk.Default.paperColor().toColor(),
    blue = SignatureInk.Blue.paperColor().toColor(),
    red = SignatureInk.Red.paperColor().toColor(),
)

private fun PdfColor.toColor() = Color(red, green, blue)

/**
 * Draws [strokes] mapping normalized coordinates to pixels as `point * scale + offset`.
 * With the defaults, coordinates are scaled by the canvas width (the space they were drawn in).
 */
fun DrawScope.drawSignatureStrokes(
    strokes: List<SignatureStroke>,
    palette: SignatureInkPalette,
    scale: Float = size.width,
    offset: Offset = Offset.Zero,
) {
    strokes.forEach { stroke ->
        drawSignatureStroke(
            points = stroke.points.map { Offset(it.x * scale + offset.x, it.y * scale + offset.y) },
            color = palette[stroke.ink],
            width = stroke.widthFraction * scale,
        )
    }
}

/**
 * Draws [strokes] scaled to fit and centered in the canvas, ignoring the empty space
 * around the signature. Used for thumbnails.
 *
 * @param padding inner padding in pixels.
 */
fun DrawScope.drawSignatureFitted(
    strokes: List<SignatureStroke>,
    palette: SignatureInkPalette,
    padding: Float = 0f,
) {
    val bounds = strokes.inkBounds() ?: return
    val minX = bounds.minX
    val minY = bounds.minY
    val boundsWidth = bounds.width
    val boundsHeight = bounds.height

    val availableWidth = max(size.width - 2 * padding, 1f)
    val availableHeight = max(size.height - 2 * padding, 1f)
    val scale = min(availableWidth / boundsWidth, availableHeight / boundsHeight)
    val offset = Offset(
        x = (size.width - boundsWidth * scale) / 2f - minX * scale,
        y = (size.height - boundsHeight * scale) / 2f - minY * scale,
    )
    drawSignatureStrokes(strokes, palette, scale, offset)
}

/** Draws a single stroke in pixel coordinates, smoothed with quadratic curves. */
fun DrawScope.drawSignatureStroke(points: List<Offset>, color: Color, width: Float) {
    when (points.size) {
        0 -> Unit
        1 -> drawCircle(color = color, radius = width / 2f, center = points.first())
        else -> drawPath(
            path = smoothPath(points),
            color = color,
            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Builds a path through the midpoints of consecutive points to hide the polyline corners. */
private fun smoothPath(points: List<Offset>): Path = Path().apply {
    moveTo(points.first().x, points.first().y)
    for (i in 1 until points.lastIndex) {
        val current = points[i]
        val next = points[i + 1]
        quadraticTo(current.x, current.y, (current.x + next.x) / 2f, (current.y + next.y) / 2f)
    }
    lineTo(points.last().x, points.last().y)
}

/** Converts a pixel position on a canvas of [canvasWidth] to a normalized [SignaturePoint]. */
fun Offset.toSignaturePoint(canvasWidth: Float) = SignaturePoint(x / canvasWidth, y / canvasWidth)
