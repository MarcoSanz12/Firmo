package com.marcosanz.firmo.domain.pdf

import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PdfSignatureGeometryTest {

    /** A4 portrait, no crop offset, no rotation. */
    private val a4 = PdfPageInfo(widthPt = 595f, heightPt = 842f)

    // Horizontal stroke: ink box (with half the stroke width) is 0.18..0.62 × 0.38..0.42,
    // so its width is 0.44 and its center (0.4, 0.4).
    private val stroke = SignatureStroke(
        points = listOf(SignaturePoint(0.2f, 0.4f), SignaturePoint(0.6f, 0.4f)),
        ink = SignatureInk.Blue,
        widthFraction = 0.04f,
    )

    private fun placed(
        rotationDegrees: Float = 0f,
        strokes: List<SignatureStroke> = listOf(stroke),
    ) = PlacedSignature(
        id = "p",
        signatureId = 1L,
        strokes = strokes,
        pageIndex = 0,
        centerX = 0.5f,
        centerY = 0.5f,
        widthFraction = 0.5f,
        rotationDegrees = rotationDegrees,
    )

    // Ink width on the page = 0.5 * 595 = 297.5 pt for 0.44 signature units.
    private val scale = 297.5f / 0.44f
    private val halfStroke = 0.2f * scale

    @Test
    fun unrotatedSignatureIsCenteredAndScaledWithYUp() {
        val path = placed().toPdfPaths(a4).single()

        val start = assertIs<PdfSegment.MoveTo>(path.segments.first())
        val end = assertIs<PdfSegment.LineTo>(path.segments.last())
        assertClose(297.5f - halfStroke, start.x)
        assertClose(421f, start.y)
        assertClose(297.5f + halfStroke, end.x)
        assertClose(421f, end.y)
        assertClose(0.04f * scale, path.lineWidth)
        assertEquals(SignatureInk.Blue.paperColor(), path.color)
    }

    @Test
    fun clockwiseRotationTurnsTheStrokeDownTheScreen() {
        val path = placed(rotationDegrees = 90f).toPdfPaths(a4).single()

        // Rotated 90° clockwise on screen the stroke goes from top to bottom, which is from
        // high to low y in PDF space.
        val start = assertIs<PdfSegment.MoveTo>(path.segments.first())
        val end = assertIs<PdfSegment.LineTo>(path.segments.last())
        assertClose(297.5f, start.x)
        assertClose(421f + halfStroke, start.y)
        assertClose(297.5f, end.x)
        assertClose(421f - halfStroke, end.y)
    }

    @Test
    fun cropBoxOriginIsAdded() {
        val cropped = a4.copy(cropLeft = 10f, cropBottom = 20f)

        val start = assertIs<PdfSegment.MoveTo>(placed().toPdfPaths(cropped).single().segments.first())

        assertClose(297.5f - halfStroke + 10f, start.x)
        assertClose(421f + 20f, start.y)
    }

    @Test
    fun pageRotationIsUndone() {
        // Displayed sizes: a rotated A4 portrait shows as landscape.
        val rotated90 = PdfPageInfo(widthPt = 842f, heightPt = 595f, rotation = 90)
        val rotated180 = PdfPageInfo(widthPt = 595f, heightPt = 842f, rotation = 180)
        val rotated270 = PdfPageInfo(widthPt = 842f, heightPt = 595f, rotation = 270)

        assertEquals(50f to 100f, rotated90.displayToUserSpace(100f, 50f))
        assertEquals(495f to 50f, rotated180.displayToUserSpace(100f, 50f))
        assertEquals(545f to 742f, rotated270.displayToUserSpace(100f, 50f))
        assertEquals(100f to 792f, a4.displayToUserSpace(100f, 50f))
    }

    @Test
    fun intermediatePointsBecomeCubicCurvesThroughMidpoints() {
        val curved = SignatureStroke(
            points = listOf(SignaturePoint(0.2f, 0.4f), SignaturePoint(0.4f, 0.2f), SignaturePoint(0.6f, 0.4f)),
            ink = SignatureInk.Default,
            widthFraction = 0.04f,
        )

        val segments = placed(strokes = listOf(curved)).toPdfPaths(a4).single().segments

        assertEquals(3, segments.size)
        assertIs<PdfSegment.MoveTo>(segments[0])
        val curve = assertIs<PdfSegment.CubicTo>(segments[1])
        val end = assertIs<PdfSegment.LineTo>(segments[2])
        // The curve ends halfway between the middle and last points; the line closes the stroke.
        assertTrue(curve.x3 < end.x)
        assertTrue(curve.y3 > end.y, "the curve end is above the last point (y up)")
    }

    @Test
    fun singlePointStrokeBecomesADot() {
        val dot = SignatureStroke(listOf(SignaturePoint(0.5f, 0.5f)), SignatureInk.Default, 0.04f)

        val segments = placed(strokes = listOf(dot)).toPdfPaths(a4).single().segments

        val move = assertIs<PdfSegment.MoveTo>(segments[0])
        val line = assertIs<PdfSegment.LineTo>(segments[1])
        assertEquals(move.x, line.x)
        assertEquals(move.y, line.y)
    }

    private fun assertClose(expected: Float, actual: Float, tolerance: Float = 0.01f) {
        assertTrue(abs(expected - actual) <= tolerance, "expected $expected but was $actual")
    }
}
