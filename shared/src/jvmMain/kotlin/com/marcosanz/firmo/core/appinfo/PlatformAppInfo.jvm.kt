package com.marcosanz.firmo.core.appinfo

import com.marcosanz.firmo.domain.model.AppPlatform

/**
 * Desktop: the packaged app (jpackage) reports its own version; when running from Gradle the
 * catalog version is used, which is also the `packageVersion` of the installers.
 */
internal actual fun currentPlatformAppInfo(): PlatformAppInfo = PlatformAppInfo(
    platform = AppPlatform.Desktop,
    versionName = System.getProperty("jpackage.app-version") ?: BuildInfo.VERSION_NAME,
    versionCode = BuildInfo.VERSION_CODE.toString(),
    runningOn = "${System.getProperty("os.name")} ${System.getProperty("os.version")} (${System.getProperty("os.arch")})",
    minimumSystem = "macOS · Windows · Linux",
)
