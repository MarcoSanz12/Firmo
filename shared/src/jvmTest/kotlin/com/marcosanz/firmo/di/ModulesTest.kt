package com.marcosanz.firmo.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureViewModel
import com.marcosanz.firmo.feature.f00_home.HomeViewModel
import com.marcosanz.firmo.feature.f01_sign_document.SignDocumentViewModel
import com.marcosanz.firmo.feature.f02_my_signatures.MySignaturesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/** Resolves every ViewModel from the real graph, so a missing Koin definition fails here and not at launch. */
@OptIn(ExperimentalCoroutinesApi::class)
class ModulesTest {

    private val database = Room.inMemoryDatabaseBuilder<FirmoDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun appModulesResolveEveryViewModel() {
        val koin = koinApplication {
            // The platform module provides the PDF engine; its on-disk database is replaced.
            modules(appModules + desktopPlatformModule + module { single<FirmoDatabase> { database } })
        }.koin

        koin.get<HomeViewModel>()
        koin.get<MySignaturesViewModel>()
        koin.get<DrawSignatureViewModel>()
        koin.get<SignDocumentViewModel>()
    }

    @Test
    fun previewModulesResolveEveryViewModel() {
        val koin = koinApplication { modules(previewModules()) }.koin

        koin.get<HomeViewModel>()
        koin.get<MySignaturesViewModel>()
        koin.get<DrawSignatureViewModel>()
        koin.get<SignDocumentViewModel>()
    }
}
