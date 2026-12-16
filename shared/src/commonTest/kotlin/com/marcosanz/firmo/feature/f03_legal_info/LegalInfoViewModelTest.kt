package com.marcosanz.firmo.feature.f03_legal_info

import com.marcosanz.firmo.domain.model.AppDetails
import com.marcosanz.firmo.domain.model.OpenSourceLibrary
import com.marcosanz.firmo.domain.model.UsedLibrary
import com.marcosanz.firmo.domain.repository.AppInfoRepository
import com.marcosanz.firmo.domain.usecase.GetAppDetailsUseCase
import com.marcosanz.firmo.domain.usecase.GetAppVersionUseCase
import com.marcosanz.firmo.domain.usecase.GetUsedLibrariesUseCase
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LegalInfoViewModelTest {

    private val details = AppDetails(
        versionName = "2.3.4",
        versionCode = "234",
        buildYear = 2026,
        buildMonth = 12,
        runningOn = "Android 16 (API 36)",
        minimumSystem = "Android 8.0+",
    )
    private val libraries = listOf(
        UsedLibrary(OpenSourceLibrary.Koin, "4.2.2"),
        UsedLibrary(OpenSourceLibrary.Room, "2.8.5"),
    )
    private val repository = object : AppInfoRepository {
        override fun getAppVersion(): String = details.versionName
        override fun getAppDetails(): AppDetails = details
        override fun getUsedLibraries(): List<UsedLibrary> = libraries
    }

    private fun createInfoViewModel() = LegalInfoViewModel(
        getAppVersion = GetAppVersionUseCase(repository),
        getUsedLibraries = GetUsedLibrariesUseCase(repository),
    )

    private fun createDetailViewModel(tab: LegalTab) = LegalDetailViewModel(
        initialTab = tab,
        getAppDetails = GetAppDetailsUseCase(repository),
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
    fun stateExposesVersionAndLibraries() {
        val state = createInfoViewModel().state.value

        assertEquals("2.3.4", state.versionName)
        assertEquals(libraries, state.libraries)
    }

    @Test
    fun cardsOpenTheirDetailTab() = runTest {
        val viewModel = createInfoViewModel()

        viewModel.onAction(LegalInfoAction.OnAboutClick)
        assertEquals(LegalInfoEvent.NavigateToDetail(LegalTab.About), viewModel.events.first())

        viewModel.onAction(LegalInfoAction.OnNoticeClick)
        assertEquals(LegalInfoEvent.NavigateToDetail(LegalTab.Notice), viewModel.events.first())
    }

    @Test
    fun libraryClickOpensItsWebsite() = runTest {
        val viewModel = createInfoViewModel()

        viewModel.onAction(LegalInfoAction.OnLibraryClick(OpenSourceLibrary.FileKit))

        assertEquals(LegalInfoEvent.OpenUrl("https://github.com/vinceglb/FileKit"), viewModel.events.first())
    }

    @Test
    fun everyLibraryLinksToAnHttpsPage() {
        OpenSourceLibrary.entries.forEach { library ->
            assertTrue(library.url.startsWith("https://"), "${library.name} has no https URL: ${library.url}")
        }
    }

    @Test
    fun backNavigatesBack() = runTest {
        val viewModel = createInfoViewModel()

        viewModel.onAction(LegalInfoAction.OnBackClick)

        assertEquals(LegalInfoEvent.NavigateBack, viewModel.events.first())
    }

    @Test
    fun detailOpensOnTheRequestedTabAndSwitchesTabs() {
        val viewModel = createDetailViewModel(LegalTab.Notice)
        assertEquals(LegalTab.Notice, viewModel.state.value.selectedTab)
        assertEquals(details, viewModel.state.value.details)

        viewModel.onAction(LegalDetailAction.OnTabSelect(LegalTab.About))

        assertEquals(LegalTab.About, viewModel.state.value.selectedTab)
    }

    @Test
    fun detailBackNavigatesBack() = runTest {
        val viewModel = createDetailViewModel(LegalTab.About)

        viewModel.onAction(LegalDetailAction.OnBackClick)

        assertEquals(LegalDetailEvent.NavigateBack, viewModel.events.first())
    }
}
