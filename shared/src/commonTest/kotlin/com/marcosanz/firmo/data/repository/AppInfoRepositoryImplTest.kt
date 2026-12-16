package com.marcosanz.firmo.data.repository

import com.marcosanz.firmo.core.appinfo.BuildInfo
import com.marcosanz.firmo.core.appinfo.currentPlatformAppInfo
import com.marcosanz.firmo.domain.model.OpenSourceLibrary
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppInfoRepositoryImplTest {

    private val repository = AppInfoRepositoryImpl()

    @Test
    fun everyLibraryHasAVersionInTheCatalog() {
        // A renamed or removed catalog entry would silently hide the library from the screen.
        val missing = OpenSourceLibrary.entries.filter { it.versionAlias !in BuildInfo.CATALOG_VERSIONS }

        assertTrue(missing.isEmpty(), "Libraries without a catalog version: $missing")
    }

    @Test
    fun librariesCarryTheirCatalogVersion() {
        val libraries = AppInfoRepositoryImpl.withVersions(OpenSourceLibrary.entries)

        assertEquals(OpenSourceLibrary.entries.size, libraries.size)
        libraries.forEach { assertEquals(BuildInfo.CATALOG_VERSIONS[it.library.versionAlias], it.version) }
    }

    @Test
    fun usedLibrariesOnlyIncludeTheCurrentPlatform() {
        val libraries = repository.getUsedLibraries()

        val platform = currentPlatformAppInfo().platform

        assertContains(libraries.map { it.library }, OpenSourceLibrary.ComposeMultiplatform)
        assertTrue(libraries.all { platform in it.library.platforms })
    }

    @Test
    fun detailsComeFromTheBuild() {
        val details = repository.getAppDetails()

        assertEquals(BuildInfo.BUILD_MONTH, "${details.buildYear}-${details.buildMonth.toString().padStart(2, '0')}")
        assertTrue(details.buildMonth in 1..12)
        assertTrue(details.versionName.isNotBlank())
        assertTrue(details.runningOn.isNotBlank())
        assertTrue(details.minimumSystem.isNotBlank())
    }
}
