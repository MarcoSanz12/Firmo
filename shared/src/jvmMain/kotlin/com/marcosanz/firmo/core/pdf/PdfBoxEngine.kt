package com.marcosanz.firmo.core.pdf

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import java.io.IOException

/** Desktop [PdfEngine] backed by Apache PDFBox. */
class PdfBoxEngine : PdfEngine {
    override suspend fun open(bytes: ByteArray): PdfDocument = withContext(Dispatchers.IO) {
        val document = try {
            Loader.loadPDF(bytes)
        } catch (e: IOException) {
            throw InvalidPdfException(e)
        }
        PdfBoxDocument(document)
    }
}

private class PdfBoxDocument(private val document: PDDocument) : PdfDocument {

    private val renderer = PDFRenderer(document)

    // PDFBox documents are not thread-safe.
    private val lock = Mutex()

    override val pageCount: Int = document.numberOfPages

    override fun pageInfo(index: Int): PdfPageInfo = document.getPage(index).toPageInfo()

    override suspend fun renderPage(index: Int, widthPx: Int): ImageBitmap = withContext(Dispatchers.IO) {
        lock.withLock {
            val scale = widthPx / pageInfo(index).widthPt
            renderer.renderImage(index, scale, ImageType.RGB).toComposeImageBitmap()
        }
    }

    override fun close() = document.close()
}

/** Page geometry from its crop box and `/Rotate` (normalized to 0, 90, 180 or 270). */
internal fun PDPage.toPageInfo(): PdfPageInfo {
    val box = cropBox
    val rotation = ((rotation % 360) + 360) % 360
    val swapped = rotation == 90 || rotation == 270
    return PdfPageInfo(
        widthPt = if (swapped) box.height else box.width,
        heightPt = if (swapped) box.width else box.height,
        cropLeft = box.lowerLeftX,
        cropBottom = box.lowerLeftY,
        rotation = rotation,
    )
}
