package com.marcosanz.firmo.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.feature.drawsignature.DrawSignatureViewModel
import com.marcosanz.firmo.feature.f00_home.HomeViewModel
import com.marcosanz.firmo.feature.f01_sign_document.SignDocumentViewModel
import com.marcosanz.firmo.feature.f02_my_signatures.MySignaturesViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.koin.core.Koin
import org.koin.core.parameter.parametersOf
import com.marcosanz.firmo.feature.f03_legal_info.LegalDetailViewModel
import com.marcosanz.firmo.feature.f03_legal_info.LegalInfoViewModel
import com.marcosanz.firmo.feature.f03_legal_info.LegalTab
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

    /** ViewModels created by a test; their database queries must stop before the database closes. */
    private val viewModels = mutableListOf<ViewModel>()

    @AfterTest
    fun tearDown() {
        // Otherwise a pending Room query fails after close() and leaks into the next test.
        viewModels.forEach { it.viewModelScope.cancel() }
        database.close()
        Dispatchers.resetMain()
    }

    private fun Koin.resolveEveryViewModel() {
        viewModels += get<HomeViewModel>()
        viewModels += get<MySignaturesViewModel>()
        viewModels += get<DrawSignatureViewModel>()
        viewModels += get<SignDocumentViewModel>()
        viewModels += get<LegalInfoViewModel>()
        viewModels += get<LegalDetailViewModel> { parametersOf(LegalTab.Notice) }
    }

    @Test
    fun appModulesResolveEveryViewModel() {
        val koin = koinApplication {
            // The platform module provides the PDF engine; its on-disk database is replaced.
            modules(appModules + desktopPlatformModule + module { single<FirmoDatabase> { database } })
        }.koin

        koin.resolveEveryViewModel()
    }

    @Test
    fun previewModulesResolveEveryViewModel() {
        val koin = koinApplication { modules(previewModules()) }.koin

        koin.resolveEveryViewModel()
    }
}
