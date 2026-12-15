package com.marcosanz.firmo.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(entities = [SignatureEntity::class], version = 1)
@ConstructedBy(FirmoDatabaseConstructor::class)
abstract class FirmoDatabase : RoomDatabase() {

    abstract fun signatureDao(): SignatureDao

    companion object {
        const val FILE_NAME = "firmo.db"
    }
}

/** Implemented by the Room compiler for every target. */
@Suppress("KotlinNoActualForExpect")
expect object FirmoDatabaseConstructor : RoomDatabaseConstructor<FirmoDatabase> {
    override fun initialize(): FirmoDatabase
}

/**
 * Finishes the platform-specific [builder] with the configuration shared by every platform:
 * the bundled SQLite driver (same SQLite version everywhere) and queries on [Dispatchers.IO].
 */
fun createFirmoDatabase(builder: RoomDatabase.Builder<FirmoDatabase>): FirmoDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
