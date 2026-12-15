package com.marcosanz.firmo.domain.model

/**
 * A signature placed on a page of a PDF that is being signed.
 *
 * Position and size are relative to the page **as displayed** (after the page's own rotation),
 * so they don't depend on the zoom or the screen:
 *
 * @param id unique id of this placement (a signature can be placed several times).
 * @param signatureId saved signature it comes from.
 * @param strokes copy of the signature's strokes at the moment it was placed.
 * @param pageIndex 0-based page.
 * @param centerX horizontal center of the signature, `0` = left edge, `1` = right edge.
 * @param centerY vertical center of the signature, `0` = top edge, `1` = bottom edge.
 * @param widthFraction width of the signature's ink box as a fraction of the page width; the
 *   height follows from the ink's aspect ratio ([SignatureBounds.aspectRatio]).
 * @param rotationDegrees clockwise rotation around the center.
 */
data class PlacedSignature(
    val id: String,
    val signatureId: Long,
    val strokes: List<SignatureStroke>,
    val pageIndex: Int,
    val centerX: Float,
    val centerY: Float,
    val widthFraction: Float,
    val rotationDegrees: Float,
)
