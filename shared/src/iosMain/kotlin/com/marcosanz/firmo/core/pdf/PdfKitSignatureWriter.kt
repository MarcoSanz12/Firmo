package com.marcosanz.firmo.core.pdf

import com.marcosanz.firmo.domain.pdf.PdfPath
import com.marcosanz.firmo.domain.pdf.PdfSegment
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGAffineTransformMakeTranslation
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRectInset
import platform.CoreGraphics.CGLineCap
import platform.CoreGraphics.CGLineJoin
import platform.PDFKit.PDFAnnotation
import platform.PDFKit.PDFAnnotationSubtypeInk
import platform.PDFKit.PDFBorder
import platform.PDFKit.PDFDocument
import platform.PDFKit.addBezierPath
import platform.UIKit.UIBezierPath
import platform.UIKit.UIColor

/**
 * iOS [PdfSignatureWriter] backed by PDFKit. Each signature path is added as an ink annotation
 * (vector), which keeps the rest of the document (forms, links, outline) untouched.
 */
class PdfKitSignatureWriter : PdfSignatureWriter {

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun write(source: ByteArray, pathsByPage: Map<Int, List<PdfPath>>): ByteArray =
        withContext(Dispatchers.IO) {
            val document = PDFDocument(data = source.toNSData())
            if (document.isLocked()) throw InvalidPdfException()
            pathsByPage.forEach { (pageIndex, paths) ->
                val page = document.pageAtIndex(pageIndex.toULong()) ?: return@forEach
                paths.forEach { path -> page.addAnnotation(path.toInkAnnotation()) }
            }
            val data = document.dataRepresentation() ?: throw InvalidPdfException()
            data.toByteArray()
        }

    @OptIn(ExperimentalForeignApi::class)
    private fun PdfPath.toInkAnnotation(): PDFAnnotation {
        val bezier = UIBezierPath()
        segments.forEach { segment ->
            when (segment) {
                is PdfSegment.MoveTo -> bezier.moveToPoint(CGPointMake(segment.x.toDouble(), segment.y.toDouble()))
                is PdfSegment.LineTo -> bezier.addLineToPoint(CGPointMake(segment.x.toDouble(), segment.y.toDouble()))
                is PdfSegment.CubicTo -> bezier.addCurveToPoint(
                    endPoint = CGPointMake(segment.x3.toDouble(), segment.y3.toDouble()),
                    controlPoint1 = CGPointMake(segment.x1.toDouble(), segment.y1.toDouble()),
                    controlPoint2 = CGPointMake(segment.x2.toDouble(), segment.y2.toDouble()),
                )
            }
        }
        bezier.lineWidth = lineWidth.toDouble()
        bezier.lineCapStyle = CGLineCap.kCGLineCapRound
        bezier.lineJoinStyle = CGLineJoin.kCGLineJoinRound

        // Annotation bounds in page space, grown so the stroke width isn't clipped.
        val inset = -lineWidth.toDouble()
        val bounds = CGRectInset(bezier.bounds, inset, inset)
        // Ink paths are expressed relative to the annotation's origin.
        bounds.useContents {
            bezier.applyTransform(CGAffineTransformMakeTranslation(-origin.x, -origin.y))
        }

        val ink = color
        return PDFAnnotation(bounds = bounds, forType = PDFAnnotationSubtypeInk, withProperties = null).apply {
            this.color = UIColor(
                red = ink.red.toDouble(),
                green = ink.green.toDouble(),
                blue = ink.blue.toDouble(),
                alpha = 1.0,
            )
            border = PDFBorder().apply { this.lineWidth = this@toInkAnnotation.lineWidth.toDouble() }
            addBezierPath(bezier)
        }
    }
}
