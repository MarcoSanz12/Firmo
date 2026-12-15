package com.marcosanz.firmo.core.pdf

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.marcosanz.firmo.domain.pdf.PdfPath
import kotlin.math.roundToInt

/**
 * [PdfEngine] for previews and tests: every "document" has [pageCount] blank A4 pages,
 * whatever the bytes are.
 */
class BlankPdfEngine(private val pageCount: Int = 3) : PdfEngine {
    override suspend fun open(bytes: ByteArray): PdfDocument = BlankPdfDocument(pageCount)
}

/** [PdfSignatureWriter] for previews and tests: returns the source unchanged. */
class PassThroughPdfSignatureWriter : PdfSignatureWriter {
    override suspend fun write(source: ByteArray, pathsByPage: Map<Int, List<PdfPath>>): ByteArray = source
}

/** A4 portrait in PDF points. */
val A4PageInfo = PdfPageInfo(widthPt = 595f, heightPt = 842f)

private class BlankPdfDocument(override val pageCount: Int) : PdfDocument {

    override fun pageInfo(index: Int): PdfPageInfo = A4PageInfo

    override suspend fun renderPage(index: Int, widthPx: Int): ImageBitmap = blankPageImage(widthPx)

    override fun close() = Unit
}

/** A white image with the proportions of an A4 page. */
fun blankPageImage(widthPx: Int = 595): ImageBitmap {
    val heightPx = (widthPx / A4PageInfo.aspectRatio).roundToInt()
    val image = ImageBitmap(widthPx, heightPx)
    Canvas(image).drawRect(
        Rect(0f, 0f, widthPx.toFloat(), heightPx.toFloat()),
        Paint().apply { color = Color.White },
    )
    return image
}
