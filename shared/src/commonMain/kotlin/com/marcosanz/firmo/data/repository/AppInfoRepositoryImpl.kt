package com.marcosanz.firmo.data.repository

import com.marcosanz.firmo.core.appinfo.BuildInfo
import com.marcosanz.firmo.core.appinfo.currentPlatformAppInfo
import com.marcosanz.firmo.domain.model.AppDetails
import com.marcosanz.firmo.domain.model.OpenSourceLibrary
import com.marcosanz.firmo.domain.model.UsedLibrary
import com.marcosanz.firmo.domain.repository.AppInfoRepository

/**
 * Reads everything from the generated `BuildInfo` (version catalog, build month) and from the
 * running platform, so nothing here changes between releases.
 */
class AppInfoRepositoryImpl : AppInfoRepository {

    private val platformInfo by lazy { currentPlatformAppInfo() }

    override fun getAppVersion(): String = platformInfo.versionName

    override fun getAppDetails(): AppDetails {
        val [year, month] = BuildInfo.BUILD_MONTH.split('-').map(String::toInt)
        return AppDetails(
            versionName = platformInfo.versionName,
            versionCode = platformInfo.versionCode,
            buildYear = year,
            buildMonth = month,
            runningOn = platformInfo.runningOn,
            minimumSystem = platformInfo.minimumSystem,
        )
    }

    override fun getUsedLibraries(): List<UsedLibrary> = withVersions(
        OpenSourceLibrary.entries.filter { platformInfo.platform in it.platforms },
    )

    internal companion object {
        /** Pairs each library with its catalog version; libraries without one are left out. */
        fun withVersions(libraries: List<OpenSourceLibrary>): List<UsedLibrary> =
            libraries.mapNotNull { library ->
                BuildInfo.CATALOG_VERSIONS[library.versionAlias]?.let { version -> UsedLibrary(library, version) }
            }
    }
}
