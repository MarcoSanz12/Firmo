package com.marcosanz.firmo.feature.drawsignature

import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class StrokeEraserTest {

    /** Horizontal line from x = 0.1 to 0.9 with only its two end points (like a fast swipe). */
    private val line = SignatureStroke(
        points = listOf(SignaturePoint(0.1f, 0.2f), SignaturePoint(0.9f, 0.2f)),
        ink = SignatureInk.Blue,
        widthFraction = 0.01f,
    )
    private val radius = 0.03f

    @Test
    fun missingTheStrokeReturnsTheSameList() {
        val strokes = listOf(line)
        val far = SignaturePoint(0.5f, 0.6f)

        assertSame(strokes, strokes.erase(far, far, radius))
    }

    @Test
    fun touchingTheMiddleSplitsTheStrokeAroundTheEraser() {
        val touch = SignaturePoint(0.5f, 0.2f)

        val pieces = listOf(line).erase(touch, touch, radius)

        assertEquals(2, pieces.size)
        val limit = radius + line.widthFraction / 2
        val left = pieces[0].points
        val right = pieces[1].points
        assertEquals(0.1f, left.first().x)
        assertEquals(0.9f, right.last().x)
        // The cut ends near the eraser edge, not at the original end points.
        assertTrue(left.last().x in (0.5f - limit - radius)..(0.5f - limit))
        assertTrue(right.first().x in (0.5f + limit)..(0.5f + limit + radius))
        assertTrue(pieces.all { it.ink == SignatureInk.Blue && it.widthFraction == line.widthFraction })
    }

    @Test
    fun touchingAnEndShortensTheStroke() {
        val touch = SignaturePoint(0.9f, 0.2f)

        val pieces = listOf(line).erase(touch, touch, radius)

        assertEquals(1, pieces.size)
        assertEquals(0.1f, pieces[0].points.first().x)
        assertTrue(pieces[0].points.last().x < 0.9f - radius)
    }

    @Test
    fun fastSwipeAcrossTheStrokeCutsItEvenWithoutAnEventOnTop() {
        // Eraser jumps from above to below the line in a single move event.
        val pieces = listOf(line).erase(SignaturePoint(0.5f, 0.0f), SignaturePoint(0.5f, 0.4f), radius)

        assertEquals(2, pieces.size)
    }

    @Test
    fun erasingAlongTheWholeStrokeRemovesIt() {
        val pieces = listOf(line).erase(SignaturePoint(0.0f, 0.2f), SignaturePoint(1.0f, 0.2f), radius)

        assertTrue(pieces.isEmpty())
    }
}
