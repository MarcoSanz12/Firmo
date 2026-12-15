package com.marcosanz.firmo.feature.drawsignature

import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Erases only the parts of the strokes covered by the eraser moving from [from] to [to]
 * (a capsule of [radius] around that segment). Strokes cut in the middle are split in two.
 *
 * All values are normalized by the pad width. Returns the same list instance when nothing
 * was touched, so callers can skip a state update.
 */
internal fun List<SignatureStroke>.erase(
    from: SignaturePoint,
    to: SignaturePoint,
    radius: Float,
): List<SignatureStroke> {
    var changed = false
    val result = flatMap { stroke ->
        val pieces = stroke.erase(from, to, radius)
        if (pieces.size != 1 || pieces[0] !== stroke) changed = true
        pieces
    }
    return if (changed) result else this
}

/** Returns `listOf(this)` when untouched, otherwise the surviving pieces (possibly none). */
private fun SignatureStroke.erase(from: SignaturePoint, to: SignaturePoint, radius: Float): List<SignatureStroke> {
    val threshold = radius + widthFraction / 2
    val thresholdSquared = threshold * threshold
    fun isErased(point: SignaturePoint) = distanceToSegmentSquared(point, from, to) <= thresholdSquared

    // Cheap early exit: keep the original instance (and its sparse points) when not touched.
    val touched = points.size == 1 && isErased(points[0]) ||
        points.zipWithNext { a, b -> segmentsWithin(a, b, from, to, threshold) }.any { it }
    if (!touched) return listOf(this)

    // Resample so a cut lands close to the eraser edge instead of at the next original point.
    val dense = densify(points, step = (radius / 2).coerceAtLeast(MIN_STEP))
    val pieces = mutableListOf<List<SignaturePoint>>()
    var current = mutableListOf<SignaturePoint>()
    for (point in dense) {
        if (isErased(point)) {
            if (current.isNotEmpty()) pieces += current
            current = mutableListOf()
        } else {
            current += point
        }
    }
    if (current.isNotEmpty()) pieces += current

    // A single leftover point would render as a stray dot.
    return pieces
        .filter { it.size >= 2 }
        .map { copy(points = it) }
}

/** `true` when segment [a]-[b] gets within [threshold] of segment [c]-[d]. */
private fun segmentsWithin(
    a: SignaturePoint,
    b: SignaturePoint,
    c: SignaturePoint,
    d: SignaturePoint,
    threshold: Float,
): Boolean {
    val thresholdSquared = threshold * threshold
    return segmentsIntersect(a, b, c, d) ||
        distanceToSegmentSquared(a, c, d) <= thresholdSquared ||
        distanceToSegmentSquared(b, c, d) <= thresholdSquared ||
        distanceToSegmentSquared(c, a, b) <= thresholdSquared ||
        distanceToSegmentSquared(d, a, b) <= thresholdSquared
}

private fun segmentsIntersect(a: SignaturePoint, b: SignaturePoint, c: SignaturePoint, d: SignaturePoint): Boolean {
    fun cross(o: SignaturePoint, p: SignaturePoint, q: SignaturePoint) =
        (p.x - o.x) * (q.y - o.y) - (p.y - o.y) * (q.x - o.x)
    val d1 = cross(c, d, a)
    val d2 = cross(c, d, b)
    val d3 = cross(a, b, c)
    val d4 = cross(a, b, d)
    return (d1 > 0) != (d2 > 0) && (d3 > 0) != (d4 > 0) && d1 != 0f && d2 != 0f && d3 != 0f && d4 != 0f
}

private fun densify(points: List<SignaturePoint>, step: Float): List<SignaturePoint> {
    if (points.size < 2) return points
    val result = ArrayList<SignaturePoint>(points.size)
    result += points.first()
    points.zipWithNext { a, b ->
        val dx = b.x - a.x
        val dy = b.y - a.y
        val steps = ceil(sqrt(dx * dx + dy * dy) / step).toInt().coerceAtLeast(1)
        for (i in 1..steps) {
            val t = i / steps.toFloat()
            result += SignaturePoint(a.x + dx * t, a.y + dy * t)
        }
    }
    return result
}

private fun distanceSquared(a: SignaturePoint, b: SignaturePoint): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return dx * dx + dy * dy
}

private fun distanceToSegmentSquared(p: SignaturePoint, a: SignaturePoint, b: SignaturePoint): Float {
    val abX = b.x - a.x
    val abY = b.y - a.y
    val lengthSquared = abX * abX + abY * abY
    if (lengthSquared == 0f) return distanceSquared(p, a)
    val t = (((p.x - a.x) * abX + (p.y - a.y) * abY) / lengthSquared).coerceIn(0f, 1f)
    return distanceSquared(p, SignaturePoint(a.x + t * abX, a.y + t * abY))
}

/** Lower bound for the resampling step, to keep point counts bounded. */
private const val MIN_STEP = 0.002f
