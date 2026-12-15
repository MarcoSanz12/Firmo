package com.marcosanz.firmo.domain.model

import kotlin.math.max

/**
 * Bounding box of a signature's ink, in the normalized space of its strokes (see
 * [SignatureStroke]), including half the stroke width so thick lines aren't clipped.
 */
data class SignatureBounds(
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float,
) {
    val width: Float get() = maxX - minX
    val height: Float get() = maxY - minY
    val centerX: Float get() = (minX + maxX) / 2f
    val centerY: Float get() = (minY + maxY) / 2f

    /** Width / height of the ink. */
    val aspectRatio: Float get() = width / height

    companion object {
        /** Minimum size on each axis, so a dot or a straight line still has a usable box. */
        const val MIN_SIZE = 0.01f
    }
}

/** Bounds of the ink in these strokes, or `null` if there are no points. */
fun List<SignatureStroke>.inkBounds(): SignatureBounds? {
    val points = flatMap { it.points }
    if (points.isEmpty()) return null
    val halfWidth = maxOf { it.widthFraction } / 2f
    val minX = points.minOf { it.x } - halfWidth
    val maxX = points.maxOf { it.x } + halfWidth
    val minY = points.minOf { it.y } - halfWidth
    val maxY = points.maxOf { it.y } + halfWidth
    val width = max(maxX - minX, SignatureBounds.MIN_SIZE)
    val height = max(maxY - minY, SignatureBounds.MIN_SIZE)
    val centerX = (minX + maxX) / 2f
    val centerY = (minY + maxY) / 2f
    return SignatureBounds(
        minX = centerX - width / 2f,
        minY = centerY - height / 2f,
        maxX = centerX + width / 2f,
        maxY = centerY + height / 2f,
    )
}
