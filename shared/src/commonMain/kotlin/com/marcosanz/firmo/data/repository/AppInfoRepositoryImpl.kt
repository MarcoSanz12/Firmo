package com.marcosanz.firmo.data.repository

import com.marcosanz.firmo.domain.repository.AppInfoRepository

class AppInfoRepositoryImpl : AppInfoRepository {

    override fun getAppVersion(): String = APP_VERSION

    private companion object {
        /** Keep in sync with `versionName` (Android) and `packageVersion` (desktop). */
        const val APP_VERSION = "1.0.0"
    }
}
