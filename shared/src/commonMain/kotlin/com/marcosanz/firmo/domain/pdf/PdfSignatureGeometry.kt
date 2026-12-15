package com.marcosanz.firmo.domain.pdf

import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.inkBounds
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Converts a placed signature into stroked paths in the PDF user space of [page]: points,
 * y axis pointing up, honoring the crop box origin and the page's own `/Rotate`.
 *
 * The curves reproduce the on-screen smoothing (quadratic curves through the midpoints of
 * consecutive points, see `drawSignatureStroke`), expressed as cubic Béziers because that is
 * what PDF content streams support. Every transform involved is affine, so the curve is built
 * in signature space and only its control points are transformed.
 */
fun PlacedSignature.toPdfPaths(page: PdfPageInfo): List<PdfPath> {
    val bounds = strokes.inkBounds() ?: return emptyList()
    val pageWidth = page.widthPt
    val pageHeight = page.heightPt
    val scale = widthFraction * pageWidth / bounds.width
    val radians = rotationDegrees * PI / 180.0
    val cos = cos(radians).toFloat()
    val sin = sin(radians).toFloat()
    val centerXPt = centerX * pageWidth
    val centerYPt = centerY * pageHeight

    // Signature space -> displayed page (points, y down) -> PDF user space (y up).
    fun map(x: Float, y: Float): Pair<Float, Float> {
        val localX = (x - bounds.centerX) * scale
        val localY = (y - bounds.centerY) * scale
        // Clockwise rotation on a y-down surface.
        val displayX = centerXPt + localX * cos - localY * sin
        val displayY = centerYPt + localX * sin + localY * cos
        return page.displayToUserSpace(displayX, displayY)
    }

    return strokes.filter { it.points.isNotEmpty() }.map { stroke ->
        PdfPath(
            segments = smoothSegments(stroke.points, ::map),
            lineWidth = stroke.widthFraction * scale,
            color = stroke.ink.paperColor(),
        )
    }
}

/**
 * Maps a point of the displayed page (points from the top-left corner, y down) to PDF user
 * space, undoing the page's clockwise `/Rotate`.
 */
internal fun PdfPageInfo.displayToUserSpace(x: Float, y: Float): Pair<Float, Float> {
    // Size of the crop box before rotation.
    val unrotatedWidth = if (rotation == 90 || rotation == 270) heightPt else widthPt
    val unrotatedHeight = if (rotation == 90 || rotation == 270) widthPt else heightPt
    val (u, v) = when (rotation) {
        90 -> y to x
        180 -> (unrotatedWidth - x) to y
        270 -> (unrotatedWidth - y) to (unrotatedHeight - x)
        else -> x to (unrotatedHeight - y)
    }
    return (cropLeft + u) to (cropBottom + v)
}

private fun smoothSegments(
    points: List<SignaturePoint>,
    map: (Float, Float) -> Pair<Float, Float>,
): List<PdfSegment> {
    fun moveTo(p: SignaturePoint) = map(p.x, p.y).let { (x, y) -> PdfSegment.MoveTo(x, y) }
    fun lineTo(p: SignaturePoint) = map(p.x, p.y).let { (x, y) -> PdfSegment.LineTo(x, y) }

    val first = points.first()
    if (points.size == 1) {
        // A zero-length line with round caps renders as a dot.
        return listOf(moveTo(first), lineTo(first))
    }
    val segments = mutableListOf<PdfSegment>(moveTo(first))
    var startX = first.x
    var startY = first.y
    for (i in 1 until points.lastIndex) {
        val control = points[i]
        val next = points[i + 1]
        val endX = (control.x + next.x) / 2f
        val endY = (control.y + next.y) / 2f
        // Quadratic (start, control, end) as a cubic Bézier.
        val (x1, y1) = map(startX + 2f / 3f * (control.x - startX), startY + 2f / 3f * (control.y - startY))
        val (x2, y2) = map(endX + 2f / 3f * (control.x - endX), endY + 2f / 3f * (control.y - endY))
        val (x3, y3) = map(endX, endY)
        segments += PdfSegment.CubicTo(x1, y1, x2, y2, x3, y3)
        startX = endX
        startY = endY
    }
    segments += lineTo(points.last())
    return segments
}
