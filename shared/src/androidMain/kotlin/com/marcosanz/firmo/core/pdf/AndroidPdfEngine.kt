package com.marcosanz.firmo.core.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/**
 * Android [PdfEngine]. Pages are rasterized with the platform [PdfRenderer] (fast, native);
 * the page geometry (crop box origin and `/Rotate`) is read with PdfBox-Android, which
 * `PdfRenderer` doesn't expose and the signature writer needs.
 */
class AndroidPdfEngine(private val context: Context) : PdfEngine {

    override suspend fun open(bytes: ByteArray): PdfDocument = withContext(Dispatchers.IO) {
        // PdfRenderer needs a seekable file descriptor, not a stream.
        val file = File.createTempFile("firmo-render-", ".pdf", context.cacheDir)
        var descriptor: ParcelFileDescriptor? = null
        var geometry: PDDocument? = null
        try {
            file.writeBytes(bytes)
            descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(descriptor)
            geometry = PDDocument.load(bytes)
            AndroidPdfDocument(file, descriptor, renderer, geometry)
        } catch (e: IOException) {
            geometry?.close()
            descriptor?.close()
            file.delete()
            throw InvalidPdfException(e)
        } catch (e: SecurityException) {
            // Password-protected document.
            geometry?.close()
            descriptor?.close()
            file.delete()
            throw InvalidPdfException(e)
        }
    }
}

private class AndroidPdfDocument(
    private val file: File,
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    private val geometry: PDDocument,
) : PdfDocument {

    // PdfRenderer allows a single open page at a time and isn't thread-safe.
    private val lock = Mutex()

    private val pageInfos: List<PdfPageInfo> = List(renderer.pageCount) { index ->
        geometry.getPage(index).toPageInfo()
    }

    override val pageCount: Int = renderer.pageCount

    override fun pageInfo(index: Int): PdfPageInfo = pageInfos[index]

    override suspend fun renderPage(index: Int, widthPx: Int): ImageBitmap = withContext(Dispatchers.IO) {
        lock.withLock {
            val info = pageInfos[index]
            val heightPx = (widthPx / info.aspectRatio).roundToInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            renderer.openPage(index).use { page ->
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
            bitmap.asImageBitmap()
        }
    }

    override fun close() {
        renderer.close()
        descriptor.close()
        geometry.close()
        file.delete()
    }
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
