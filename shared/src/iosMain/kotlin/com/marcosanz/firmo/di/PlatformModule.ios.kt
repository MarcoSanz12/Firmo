package com.marcosanz.firmo.di

import androidx.room.Room
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.data.local.createFirmoDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** iOS dependencies. The database lives in the app's Application Support directory. */
val iosPlatformModule: Module = module {
    single<FirmoDatabase> {
        createFirmoDatabase(
            Room.databaseBuilder<FirmoDatabase>(
                name = "${applicationSupportDirectory()}/${FirmoDatabase.FILE_NAME}",
            ),
        )
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun applicationSupportDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Application Support directory not available" }
}
