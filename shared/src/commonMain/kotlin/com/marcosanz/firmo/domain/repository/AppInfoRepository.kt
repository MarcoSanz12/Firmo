package com.marcosanz.firmo.domain.repository

import com.marcosanz.firmo.domain.model.AppDetails
import com.marcosanz.firmo.domain.model.UsedLibrary

/** Static information about the running app. */
interface AppInfoRepository {
    /** User-facing version name, e.g. `1.0.0`. */
    fun getAppVersion(): String

    /** Version, build date and system facts for the "Technical details" section. */
    fun getAppDetails(): AppDetails

    /** Open-source libraries included on the current platform, with their versions. */
    fun getUsedLibraries(): List<UsedLibrary>
}
