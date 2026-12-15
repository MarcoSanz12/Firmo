package com.marcosanz.firmo.core.pdf

import androidx.compose.ui.graphics.ImageBitmap
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.PDFKit.PDFDocument
import platform.PDFKit.PDFPage
import platform.PDFKit.kPDFDisplayBoxCropBox
import platform.UIKit.UIImagePNGRepresentation
import platform.posix.memcpy
import kotlin.math.roundToInt

/** iOS [PdfEngine] backed by PDFKit. */
class PdfKitEngine : PdfEngine {
    override suspend fun open(bytes: ByteArray): PdfDocument = withContext(Dispatchers.IO) {
        val document = PDFDocument(data = bytes.toNSData())
        // A locked document is password protected: it can't be rendered nor signed.
        if (document.isLocked()) throw InvalidPdfException()
        PdfKitDocument(document)
    }
}

private class PdfKitDocument(private val document: PDFDocument) : PdfDocument {

    private val lock = Mutex()

    override val pageCount: Int = document.pageCount.toInt()

    override fun pageInfo(index: Int): PdfPageInfo = page(index).toPageInfo()

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun renderPage(index: Int, widthPx: Int): ImageBitmap = withContext(Dispatchers.IO) {
        lock.withLock {
            val info = pageInfo(index)
            val heightPx = (widthPx / info.aspectRatio).roundToInt().coerceAtLeast(1)
            // The thumbnail is drawn on white and already honors the page rotation. Its size is
            // in points; the PNG may come out at screen scale, which only adds sharpness.
            val image = page(index).thumbnailOfSize(
                CGSizeMake(widthPx.toDouble(), heightPx.toDouble()),
                kPDFDisplayBoxCropBox,
            )
            val png = UIImagePNGRepresentation(image) ?: error("Could not encode page $index")
            png.toByteArray().decodeToImageBitmap()
        }
    }

    override fun close() = Unit // PDFDocument is released by ARC.

    private fun page(index: Int): PDFPage =
        document.pageAtIndex(index.toULong()) ?: error("Page $index out of range")
}

/** Page geometry from its crop box and `/Rotate` (normalized to 0, 90, 180 or 270). */
@OptIn(ExperimentalForeignApi::class)
internal fun PDFPage.toPageInfo(): PdfPageInfo {
    val rotation = ((rotation.toInt() % 360) + 360) % 360
    val swapped = rotation == 90 || rotation == 270
    return boundsForBox(kPDFDisplayBoxCropBox).useContents {
        val width = size.width.toFloat()
        val height = size.height.toFloat()
        PdfPageInfo(
            widthPt = if (swapped) height else width,
            heightPt = if (swapped) width else height,
            cropLeft = origin.x.toFloat(),
            cropBottom = origin.y.toFloat(),
            rotation = rotation,
        )
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal fun ByteArray.toNSData(): NSData = usePinned { pinned ->
    NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
}

@OptIn(ExperimentalForeignApi::class)
internal fun NSData.toByteArray(): ByteArray {
    val result = ByteArray(length.toInt())
    if (result.isNotEmpty()) {
        result.usePinned { pinned -> memcpy(pinned.addressOf(0), bytes, length) }
    }
    return result
}
