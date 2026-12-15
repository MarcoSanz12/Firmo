package com.marcosanz.firmo.core.pdf

import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.usecase.SignPdfUseCase
import kotlinx.coroutines.test.runTest
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * End-to-end check of the desktop pipeline: placement → geometry → PDFBox content stream,
 * verified by rendering the result and looking for ink where it was placed on screen.
 */
class PdfBoxSignatureWriterTest {

    private val signPdf = SignPdfUseCase(PdfBoxSignatureWriter())

    /** A thick horizontal stroke, easy to find in a rendering. */
    private val strokes = listOf(
        SignatureStroke(
            points = listOf(SignaturePoint(0.2f, 0.5f), SignaturePoint(0.8f, 0.5f)),
            ink = SignatureInk.Default,
            widthFraction = 0.08f,
        ),
    )

    private fun placement(pageIndex: Int) = PlacedSignature(
        id = "p$pageIndex",
        signatureId = 1L,
        strokes = strokes,
        pageIndex = pageIndex,
        centerX = 0.25f,
        centerY = 0.75f,
        widthFraction = 0.3f,
        rotationDegrees = 0f,
    )

    @Test
    fun signatureIsDrawnWhereItWasPlacedOnScreen() = runTest {
        // Page 0: plain A4. Page 1: A4 with /Rotate 90 and a shifted crop box.
        val source = pdfBytes { document ->
            document.addPage(PDPage(PDRectangle.A4))
            document.addPage(
                PDPage(PDRectangle.A4).apply {
                    rotation = 90
                    cropBox = PDRectangle(20f, 30f, 500f, 700f)
                },
            )
        }
        val pages = Loader.loadPDF(source).use { document -> document.pages.map { it.toPageInfo() } }

        val signed = signPdf(source, pages, listOf(placement(0), placement(1)))

        Loader.loadPDF(signed).use { document ->
            assertEquals(2, document.numberOfPages)
            val renderer = PDFRenderer(document)
            repeat(2) { pageIndex ->
                // PDFBox renders the crop box with /Rotate applied, i.e. as the user saw it.
                val image = renderer.renderImage(pageIndex, 1f, ImageType.RGB)
                assertTrue(image.hasInkAround(0.25f, 0.75f), "page $pageIndex: ink at the placement")
                assertFalse(image.hasInkAround(0.75f, 0.25f), "page $pageIndex: opposite corner is blank")
            }
        }
    }

    @Test
    fun pagesWithoutSignaturesAreUntouched() = runTest {
        val source = pdfBytes { it.addPage(PDPage(PDRectangle.A4)) }
        val pages = Loader.loadPDF(source).use { document -> document.pages.map { it.toPageInfo() } }

        val signed = signPdf(source, pages, emptyList())

        Loader.loadPDF(signed).use { document ->
            val image = PDFRenderer(document).renderImage(0, 1f, ImageType.RGB)
            assertFalse(image.hasInkAround(0.5f, 0.5f, radius = 0.5f))
        }
    }

    @Test
    fun invalidBytesAreReported() = runTest {
        assertFailsWith<InvalidPdfException> {
            PdfBoxSignatureWriter().write(byteArrayOf(1, 2, 3), emptyMap())
        }
    }

    private fun pdfBytes(build: (PDDocument) -> Unit): ByteArray = PDDocument().use { document ->
        build(document)
        ByteArrayOutputStream().also { document.save(it) }.toByteArray()
    }

    /** Whether there is a dark pixel within [radius] (fraction of the width) of a relative point. */
    private fun BufferedImage.hasInkAround(fx: Float, fy: Float, radius: Float = 0.1f): Boolean {
        val r = (radius * width).toInt()
        val cx = (fx * width).toInt()
        val cy = (fy * height).toInt()
        for (y in (cy - r).coerceAtLeast(0) until (cy + r).coerceAtMost(height)) {
            for (x in (cx - r).coerceAtLeast(0) until (cx + r).coerceAtMost(width)) {
                val rgb = getRGB(x, y)
                val red = (rgb shr 16) and 0xFF
                val green = (rgb shr 8) and 0xFF
                val blue = rgb and 0xFF
                if (red < 100 && green < 100 && blue < 100) return true
            }
        }
        return false
    }
}
