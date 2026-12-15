package com.marcosanz.firmo.domain.pdf

import com.marcosanz.firmo.domain.model.SignatureInk

/**
 * Geometry of a PDF page, in PDF points (1/72 inch).
 *
 * @param widthPt width of the page **as displayed**, i.e. after applying [rotation].
 * @param heightPt height of the page as displayed.
 * @param cropLeft x of the crop box origin in PDF user space.
 * @param cropBottom y of the crop box origin in PDF user space.
 * @param rotation page `/Rotate` value, clockwise: 0, 90, 180 or 270.
 */
data class PdfPageInfo(
    val widthPt: Float,
    val heightPt: Float,
    val cropLeft: Float = 0f,
    val cropBottom: Float = 0f,
    val rotation: Int = 0,
) {
    /** Displayed width / height. */
    val aspectRatio: Float get() = widthPt / heightPt
}

/** RGB color with components in `0..1`. */
data class PdfColor(val red: Float, val green: Float, val blue: Float)

/** One drawing instruction of a [PdfPath], in PDF user space (points, y up). */
sealed interface PdfSegment {
    data class MoveTo(val x: Float, val y: Float) : PdfSegment
    data class LineTo(val x: Float, val y: Float) : PdfSegment
    data class CubicTo(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        val x3: Float,
        val y3: Float,
    ) : PdfSegment
}

/** A stroked path (round caps and joins) ready to be written into a PDF page. */
data class PdfPath(
    val segments: List<PdfSegment>,
    val lineWidth: Float,
    val color: PdfColor,
)

/**
 * Ink colors used on paper. Unlike the on-screen palette they never follow the dark theme:
 * the default ink is always black on a document.
 */
fun SignatureInk.paperColor(): PdfColor = when (this) {
    SignatureInk.Default -> PdfColor(0x0A / 255f, 0x0A / 255f, 0x0A / 255f) // #0A0A0A
    SignatureInk.Blue -> PdfColor(0x1D / 255f, 0x4E / 255f, 0xD8 / 255f) // #1D4ED8
    SignatureInk.Red -> PdfColor(0xDC / 255f, 0x26 / 255f, 0x26 / 255f) // #DC2626
}
