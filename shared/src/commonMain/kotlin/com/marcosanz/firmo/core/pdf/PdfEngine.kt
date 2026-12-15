package com.marcosanz.firmo.core.pdf

import androidx.compose.ui.graphics.ImageBitmap
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.marcosanz.firmo.domain.pdf.PdfPath

/**
 * Opens PDFs for display. Each platform provides its own implementation (Android `PdfRenderer`,
 * iOS PDFKit, desktop PDFBox), bound in its Koin platform module.
 */
interface PdfEngine {
    /**
     * @throws InvalidPdfException if [bytes] is not a PDF that can be opened (corrupt,
     *   password protected…).
     */
    suspend fun open(bytes: ByteArray): PdfDocument
}

/** An open PDF. Must be [close]d when no longer displayed. */
interface PdfDocument : AutoCloseable {
    val pageCount: Int

    /** Geometry of page [index] (0-based). */
    fun pageInfo(index: Int): PdfPageInfo

    /**
     * Renders page [index] on a white background, [widthPx] pixels wide (the height follows the
     * page's aspect ratio). Runs off the main thread.
     */
    suspend fun renderPage(index: Int, widthPx: Int): ImageBitmap
}

/** Writes signatures into PDF files. One implementation per platform. */
interface PdfSignatureWriter {
    /**
     * Returns a copy of [source] with [pathsByPage] (page index → paths in that page's PDF user
     * space) drawn on top of the existing content.
     */
    suspend fun write(source: ByteArray, pathsByPage: Map<Int, List<PdfPath>>): ByteArray
}

/** The file can't be opened as a PDF. */
class InvalidPdfException(cause: Throwable? = null) : Exception("Invalid or unsupported PDF", cause)
