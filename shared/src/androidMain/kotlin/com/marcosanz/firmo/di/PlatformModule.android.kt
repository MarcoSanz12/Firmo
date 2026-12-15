package com.marcosanz.firmo.di

import android.content.Context
import androidx.room.Room
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.data.local.createFirmoDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android dependencies that need a [Context]. The database lives in the app's private
 * `databases/` directory.
 */
fun androidPlatformModule(context: Context): Module = module {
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
