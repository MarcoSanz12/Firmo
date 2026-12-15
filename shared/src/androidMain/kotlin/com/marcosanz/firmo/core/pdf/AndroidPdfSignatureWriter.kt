package com.marcosanz.firmo.core.pdf

import com.marcosanz.firmo.domain.pdf.PdfPath
import com.marcosanz.firmo.domain.pdf.PdfSegment
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Android [PdfSignatureWriter] backed by PdfBox-Android. Signatures are appended to the page
 * content as vector paths, so they become part of the page (not an annotation).
 *
 * Requires `PDFBoxResourceLoader.init(context)` (done in `androidPlatformModule`).
 */
class AndroidPdfSignatureWriter : PdfSignatureWriter {

    override suspend fun write(source: ByteArray, pathsByPage: Map<Int, List<PdfPath>>): ByteArray =
        withContext(Dispatchers.IO) {
            val document = try {
                PDDocument.load(source)
            } catch (e: IOException) {
                throw InvalidPdfException(e)
            }
            document.use {
                pathsByPage.forEach { (pageIndex, paths) ->
                    if (paths.isEmpty() || pageIndex !in 0 until document.numberOfPages) return@forEach
                    val page = document.getPage(pageIndex)
                    // APPEND + resetContext: draw on top, unaffected by the page's own graphics state.
                    PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)
                        .use { stream -> paths.forEach { stream.drawPath(it) } }
                }
                ByteArrayOutputStream().also { document.save(it) }.toByteArray()
            }
        }

    private fun PDPageContentStream.drawPath(path: PdfPath) {
        setStrokingColor(path.color.red, path.color.green, path.color.blue)
        setLineWidth(path.lineWidth)
        setLineCapStyle(ROUND)
        setLineJoinStyle(ROUND)
        path.segments.forEach { segment ->
            when (segment) {
                is PdfSegment.MoveTo -> moveTo(segment.x, segment.y)
                is PdfSegment.LineTo -> lineTo(segment.x, segment.y)
                is PdfSegment.CubicTo ->
                    curveTo(segment.x1, segment.y1, segment.x2, segment.y2, segment.x3, segment.y3)
            }
        }
        stroke()
    }

    private companion object {
        /** PDF line cap / join style 1: round. */
        const val ROUND = 1
    }
}
