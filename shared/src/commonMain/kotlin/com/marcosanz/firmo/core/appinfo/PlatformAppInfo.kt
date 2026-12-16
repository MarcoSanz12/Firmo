package com.marcosanz.firmo.core.appinfo

import com.marcosanz.firmo.domain.model.AppPlatform

/**
 * App and system facts that only the platform knows, read at runtime.
 *
 * @param versionName installed version name, e.g. `1.0.0`.
 * @param versionCode installed build number, e.g. `1`.
 * @param runningOn system the app runs on, e.g. `Android 16 (API 36)` or `Mac OS X 15.2 (aarch64)`.
 * @param minimumSystem oldest supported system, e.g. `Android 8.0+` or `iOS 16.0+`.
 */
internal data class PlatformAppInfo(
    val platform: AppPlatform,
    val versionName: String,
    val versionCode: String,
    val runningOn: String,
    val minimumSystem: String,
)

/** Reads the [PlatformAppInfo] of the running app. */
internal expect fun currentPlatformAppInfo(): PlatformAppInfo
