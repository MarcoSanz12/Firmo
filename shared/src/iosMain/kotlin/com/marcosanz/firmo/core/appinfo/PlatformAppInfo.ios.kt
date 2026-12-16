package com.marcosanz.firmo.core.appinfo

import com.marcosanz.firmo.domain.model.AppPlatform
import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

/**
 * iOS: version and minimum system come from the app's Info.plist (`MARKETING_VERSION`,
 * `CURRENT_PROJECT_VERSION` and the deployment target set in Xcode).
 */
internal actual fun currentPlatformAppInfo(): PlatformAppInfo = PlatformAppInfo(
    platform = AppPlatform.Ios,
    versionName = infoString("CFBundleShortVersionString") ?: BuildInfo.VERSION_NAME,
    versionCode = infoString("CFBundleVersion") ?: BuildInfo.VERSION_CODE.toString(),
    runningOn = "${UIDevice.currentDevice.systemName} ${UIDevice.currentDevice.systemVersion}",
    minimumSystem = infoString("MinimumOSVersion")?.let { "iOS $it+" } ?: "iOS",
)

private fun infoString(key: String): String? =
    NSBundle.mainBundle.objectForInfoDictionaryKey(key) as? String
