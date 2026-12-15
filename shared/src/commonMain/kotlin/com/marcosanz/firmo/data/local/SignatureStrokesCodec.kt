package com.marcosanz.firmo.data.local

import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

/**
 * Converts signature strokes to and from the compact JSON stored in [SignatureEntity.strokesJson].
 *
 * Points are stored as a flat `[x0, y0, x1, y1, …]` array rounded to 4 decimals,
 * which keeps a typical signature at a few KB.
 */
class SignatureStrokesCodec(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {

    fun encode(strokes: List<SignatureStroke>): String =
        json.encodeToString(strokes.map { it.toDto() })

    fun decode(value: String): List<SignatureStroke> =
        json.decodeFromString<List<StrokeDto>>(value).map { it.toDomain() }

    @Serializable
    private data class StrokeDto(
        val ink: String,
        val width: Float,
        val points: List<Float>,
    )

    private fun SignatureStroke.toDto() = StrokeDto(
        ink = ink.name,
        width = widthFraction.rounded(),
        points = points.flatMap { listOf(it.x.rounded(), it.y.rounded()) },
    )

    private fun StrokeDto.toDomain() = SignatureStroke(
        points = points.chunked(2).filter { it.size == 2 }.map { (x, y) -> SignaturePoint(x, y) },
        ink = SignatureInk.entries.firstOrNull { it.name == ink } ?: SignatureInk.Default,
        widthFraction = width,
    )

    private fun Float.rounded(): Float = (this * PRECISION).roundToInt() / PRECISION

    private companion object {
        const val PRECISION = 10_000f
    }
}
