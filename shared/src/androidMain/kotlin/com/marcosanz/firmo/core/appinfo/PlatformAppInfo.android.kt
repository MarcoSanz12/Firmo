package com.marcosanz.firmo.core.appinfo

import android.os.Build
import com.marcosanz.firmo.domain.model.AppPlatform

/** Android: the version comes from the same catalog entries as the app's `versionName`/`versionCode`. */
internal actual fun currentPlatformAppInfo(): PlatformAppInfo = PlatformAppInfo(
    platform = AppPlatform.Android,
    versionName = BuildInfo.VERSION_NAME,
    versionCode = BuildInfo.VERSION_CODE.toString(),
    runningOn = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    minimumSystem = "Android ${androidRelease(BuildInfo.ANDROID_MIN_SDK)}+",
)

/** Marketing version of an API level; falls back to "API n" for levels newer than this table. */
private fun androidRelease(apiLevel: Int): String = when (apiLevel) {
    21 -> "5.0"
    22 -> "5.1"
    23 -> "6.0"
    24 -> "7.0"
    25 -> "7.1"
    26 -> "8.0"
    27 -> "8.1"
    28 -> "9"
    29 -> "10"
    30 -> "11"
    31 -> "12"
    32 -> "12L"
    33 -> "13"
    34 -> "14"
    35 -> "15"
    36 -> "16"
    37 -> "17"
    else -> "API $apiLevel"
}
