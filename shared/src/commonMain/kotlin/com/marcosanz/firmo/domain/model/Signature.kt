package com.marcosanz.firmo.domain.model

/**
 * A handwritten signature saved by the user.
 *
 * @param number sequential number assigned on creation, used for the default display name.
 * @param name custom name, or `null` to use the default "Signature N" name.
 * @param strokes vector strokes; rendered at any size without quality loss.
 * @param isFavorite favorites are listed first; several signatures can be favorites.
 * @param createdAtMillis creation time (epoch millis).
 * @param lastUsedAtMillis last time it was placed on a document (epoch millis), or `null` if never used.
 */
data class Signature(
    val id: Long,
    val number: Int,
    val name: String?,
    val strokes: List<SignatureStroke>,
    val isFavorite: Boolean,
    val createdAtMillis: Long,
    val lastUsedAtMillis: Long?,
) {
    /** Time used to sort non-favorite signatures: last use, or creation if never used. */
    val recencyMillis: Long get() = lastUsedAtMillis ?: createdAtMillis

    companion object {
        /**
         * Display order of the signature list: the favorite first, then by [recencyMillis]
         * (most recent first), then newest id. Must match the SQL `ORDER BY` in `SignatureDao`.
         */
        val DisplayOrder: Comparator<Signature> =
            compareByDescending<Signature> { it.isFavorite }
                .thenByDescending { it.recencyMillis }
                .thenByDescending { it.id }
    }
}

/**
 * One continuous stroke of a signature.
 *
 * Coordinates are normalized by the width of the drawing area on **both** axes
 * (`x` in `[0, 1]`, `y` in `[0, height / width]`), so the signature keeps its proportions
 * regardless of the screen it was drawn on.
 *
 * @param widthFraction stroke width relative to the drawing area width.
 */
data class SignatureStroke(
    val points: List<SignaturePoint>,
    val ink: SignatureInk,
    val widthFraction: Float,
)

/** A point of a [SignatureStroke], normalized by the drawing area width. */
data class SignaturePoint(val x: Float, val y: Float)

/**
 * Semantic ink color. The actual color depends on where the signature is rendered:
 * [Default] is black on paper/light theme and white on the dark theme.
 */
enum class SignatureInk { Default, Blue, Red }
