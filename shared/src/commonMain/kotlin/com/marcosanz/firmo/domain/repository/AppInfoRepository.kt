package com.marcosanz.firmo.domain.repository

/** Static information about the running app. */
interface AppInfoRepository {
    /** User-facing version name, e.g. `1.0.0`. */
    fun getAppVersion(): String
}
