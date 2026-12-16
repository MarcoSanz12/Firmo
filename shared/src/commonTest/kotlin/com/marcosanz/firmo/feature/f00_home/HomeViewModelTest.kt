package com.marcosanz.firmo.feature.f00_home

import com.marcosanz.firmo.data.repository.InMemorySignatureRepository
import com.marcosanz.firmo.domain.repository.AppInfoRepository
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.domain.usecase.GetAppVersionUseCase
import com.marcosanz.firmo.domain.usecase.ObserveSignatureCountUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val signatureRepository = InMemorySignatureRepository(SignaturePreviewData.signatures)

    private val fakeAppInfoRepository = object : AppInfoRepository {
        override fun getAppVersion(): String = "9.9.9"
        override fun getAppDetails() = error("Not used by Home")
        override fun getUsedLibraries() = error("Not used by Home")
    }

    private fun createViewModel() = HomeViewModel(
        observeSignatureCount = ObserveSignatureCountUseCase(signatureRepository),
        getAppVersion = GetAppVersionUseCase(fakeAppInfoRepository),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun stateExposesAppVersion() {
        val viewModel = createViewModel()

        assertEquals("9.9.9", viewModel.state.value.appVersion)
    }

    @Test
    fun stateFollowsSignatureCount() = runTest {
        val viewModel = createViewModel()
        assertEquals(3, viewModel.state.value.signatureCount)

        signatureRepository.deleteSignatures(setOf(1))
        assertEquals(2, viewModel.state.value.signatureCount)
    }

    @Test
    fun signDocumentClickEmitsNavigation() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(HomeAction.OnSignDocumentClick)

        assertEquals(HomeEvent.NavigateToSignDocument, viewModel.events.first())
    }

    @Test
    fun mySignaturesClickEmitsNavigation() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(HomeAction.OnMySignaturesClick)

        assertEquals(HomeEvent.NavigateToMySignatures, viewModel.events.first())
    }

    @Test
    fun legalInfoClickEmitsNavigation() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(HomeAction.OnLegalInfoClick)

        assertEquals(HomeEvent.NavigateToLegalInfo, viewModel.events.first())
    }
}
