package com.marcosanz.firmo.ui.signature

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlin.math.PI
import kotlin.math.sin

/** Sample signatures for previews (generated curves, no real user data). */
object SignaturePreviewData {

    private const val DAY_MILLIS = 86_400_000L
    private const val NOW = 1_797_292_800_000L // 14 Dec 2026

    val loopStrokes: List<SignatureStroke> = listOf(
        wave(amplitude = 0.06f, cycles = 3.5f, startX = 0.08f, endX = 0.9f, baseY = 0.2f),
        line(SignaturePoint(0.12f, 0.29f), SignaturePoint(0.86f, 0.27f)),
    )

    val quickStrokes: List<SignatureStroke> = listOf(
        wave(amplitude = 0.08f, cycles = 2f, startX = 0.12f, endX = 0.85f, baseY = 0.2f, ink = SignatureInk.Blue),
    )

    val initialsStrokes: List<SignatureStroke> = listOf(
        polyline(0.2f to 0.3f, 0.26f to 0.1f, 0.33f to 0.24f, 0.4f to 0.1f, 0.46f to 0.3f),
        wave(amplitude = 0.07f, cycles = 1f, startX = 0.55f, endX = 0.75f, baseY = 0.2f, ink = SignatureInk.Red),
    )

    val signatures: List<Signature> = listOf(
        Signature(
            id = 1, number = 1, name = "Firma completa", strokes = loopStrokes, isFavorite = true,
            createdAtMillis = NOW - 30 * DAY_MILLIS, lastUsedAtMillis = NOW,
        ),
        Signature(
            id = 2, number = 2, name = "Rúbrica rápida", strokes = quickStrokes, isFavorite = false,
            createdAtMillis = NOW - 20 * DAY_MILLIS, lastUsedAtMillis = NOW - 4 * DAY_MILLIS,
        ),
        Signature(
            id = 3, number = 3, name = null, strokes = initialsStrokes, isFavorite = false,
            createdAtMillis = NOW - 12 * DAY_MILLIS, lastUsedAtMillis = null,
        ),
    )

    private fun wave(
        amplitude: Float,
        cycles: Float,
        startX: Float,
        endX: Float,
        baseY: Float,
        ink: SignatureInk = SignatureInk.Default,
    ): SignatureStroke {
        val steps = 60
        val points = (0..steps).map { step ->
            val t = step / steps.toFloat()
            SignaturePoint(
                x = startX + (endX - startX) * t,
                y = baseY + amplitude * sin(2 * PI * cycles * t).toFloat(),
            )
        }
        return SignatureStroke(points = points, ink = ink, widthFraction = 0.008f)
    }

    private fun line(from: SignaturePoint, to: SignaturePoint) =
        SignatureStroke(points = listOf(from, to), ink = SignatureInk.Default, widthFraction = 0.006f)

    private fun polyline(vararg points: Pair<Float, Float>) = SignatureStroke(
        points = points.map { SignaturePoint(it.first, it.second) },
        ink = SignatureInk.Default,
        widthFraction = 0.008f,
    )
}
