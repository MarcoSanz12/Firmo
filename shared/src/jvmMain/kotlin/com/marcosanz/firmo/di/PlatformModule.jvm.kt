package com.marcosanz.firmo.di

import androidx.room.Room
import com.marcosanz.firmo.core.pdf.PdfBoxEngine
import com.marcosanz.firmo.core.pdf.PdfBoxSignatureWriter
import com.marcosanz.firmo.core.pdf.PdfEngine
import com.marcosanz.firmo.core.pdf.PdfSignatureWriter
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.data.local.createFirmoDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

/**
 * Desktop dependencies. The database lives in the OS-specific per-user app data directory;
 * PDFs are rendered and written with Apache PDFBox.
 */
val desktopPlatformModule: Module = module {
    single<PdfEngine> { PdfBoxEngine() }
    single<PdfSignatureWriter> { PdfBoxSignatureWriter() }
    single<FirmoDatabase> {
        createFirmoDatabase(
            Room.databaseBuilder<FirmoDatabase>(
                name = File(appDataDirectory(), FirmoDatabase.FILE_NAME).absolutePath,
            ),
        )
    }
}

/**
 * macOS: `~/Library/Application Support/Firmo`, Windows: `%APPDATA%\Firmo`,
 * Linux: `$XDG_DATA_HOME/firmo` (defaults to `~/.local/share/firmo`).
 */
private fun appDataDirectory(): File {
    val os = System.getProperty("os.name").lowercase()
    val home = System.getProperty("user.home")
    val directory = when {
        "mac" in os -> File(home, "Library/Application Support/Firmo")
        "win" in os -> File(System.getenv("APPDATA") ?: home, "Firmo")
        else -> File(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "firmo")
    }
    directory.mkdirs()
    return directory
}
