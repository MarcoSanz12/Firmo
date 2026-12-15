package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.core.pdf.PdfSignatureWriter
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.marcosanz.firmo.domain.pdf.toPdfPaths

/** Produces a signed copy of a PDF with every placed signature drawn as vector paths. */
class SignPdfUseCase(
    private val writer: PdfSignatureWriter,
) {
    /**
     * @param source original PDF bytes; they are not modified.
     * @param pages geometry of every page, indexed like the document.
     * @return the bytes of the signed PDF.
     */
    suspend operator fun invoke(
        source: ByteArray,
        pages: List<PdfPageInfo>,
        placements: List<PlacedSignature>,
    ): ByteArray {
        val pathsByPage = placements
            .filter { it.pageIndex in pages.indices }
            .groupBy { it.pageIndex }
            .mapValues { (pageIndex, onPage) -> onPage.flatMap { it.toPdfPaths(pages[pageIndex]) } }
        return writer.write(source, pathsByPage)
    }
}
