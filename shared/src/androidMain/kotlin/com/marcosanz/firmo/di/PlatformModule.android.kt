package com.marcosanz.firmo.di

import android.content.Context
import androidx.room.Room
import com.marcosanz.firmo.core.pdf.AndroidPdfEngine
import com.marcosanz.firmo.core.pdf.AndroidPdfSignatureWriter
import com.marcosanz.firmo.core.pdf.PdfEngine
import com.marcosanz.firmo.core.pdf.PdfSignatureWriter
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.marcosanz.firmo.data.local.createFirmoDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android dependencies that need a [Context]. The database lives in the app's private
 * `databases/` directory; PDFs are rendered with `PdfRenderer` and written with PdfBox-Android.
 */
fun androidPlatformModule(context: Context): Module = module {
    single<PdfEngine> {
        // PdfBox-Android loads its fonts and glyph lists from the app assets. Idempotent.
        PDFBoxResourceLoader.init(context.applicationContext)
        AndroidPdfEngine(context.applicationContext)
    }
    single<PdfSignatureWriter> {
        PDFBoxResourceLoader.init(context.applicationContext)
        AndroidPdfSignatureWriter()
    }
    single<FirmoDatabase> {
        val appContext = context.applicationContext
        createFirmoDatabase(
            Room.databaseBuilder<FirmoDatabase>(
                context = appContext,
                name = appContext.getDatabasePath(FirmoDatabase.FILE_NAME).absolutePath,
            ),
        )
    }
}
