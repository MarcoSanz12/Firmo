package com.marcosanz.firmo.domain.model

/** Platform the app is running on. */
enum class AppPlatform { Android, Ios, Desktop }

/**
 * Technical facts about the installed app, read from the build and the running system so they
 * never need manual updates.
 *
 * @param versionName user-facing version, e.g. `1.0.0`.
 * @param versionCode build number, e.g. `1`.
 * @param buildYear year the app was built.
 * @param buildMonth month the app was built, 1 (January) to 12.
 * @param runningOn system the app runs on now, e.g. `Android 16 (API 36)`.
 * @param minimumSystem oldest supported system, e.g. `Android 8.0+`.
 */
data class AppDetails(
    val versionName: String,
    val versionCode: String,
    val buildYear: Int,
    val buildMonth: Int,
    val runningOn: String,
    val minimumSystem: String,
)

/**
 * Open-source library shown in "Legal information".
 *
 * @param displayName name as its authors write it.
 * @param versionAlias key of its version in the version catalog (`gradle/libs.versions.toml`),
 *   with dots instead of dashes.
 * @param url project website or source repository, opened when the library is tapped.
 * @param platforms platforms whose build includes it.
 */
enum class OpenSourceLibrary(
    val displayName: String,
    val versionAlias: String,
    val url: String,
    val platforms: Set<AppPlatform> = AppPlatform.entries.toSet(),
) {
    ComposeMultiplatform(
        "Compose Multiplatform",
        "composeMultiplatform",
        "https://github.com/JetBrains/compose-multiplatform",
    ),
    Kotlin("Kotlin", "kotlin", "https://kotlinlang.org"),
    KotlinxCoroutines("kotlinx.coroutines", "kotlinx.coroutines", "https://github.com/Kotlin/kotlinx.coroutines"),
    KotlinxSerialization(
        "kotlinx.serialization",
        "kotlinx.serialization",
        "https://github.com/Kotlin/kotlinx.serialization",
    ),
    KotlinxDatetime("kotlinx-datetime", "kotlinx.datetime", "https://github.com/Kotlin/kotlinx-datetime"),
    Lifecycle(
        "AndroidX Lifecycle",
        "androidx.lifecycle",
        "https://developer.android.com/jetpack/androidx/releases/lifecycle",
    ),
    Navigation3(
        "Navigation 3",
        "navigation3",
        "https://developer.android.com/jetpack/androidx/releases/navigation3",
    ),
    Koin("Koin", "koin", "https://insert-koin.io"),
    Room("Room", "room", "https://developer.android.com/jetpack/androidx/releases/room"),
    Sqlite("SQLite (AndroidX)", "sqlite", "https://developer.android.com/jetpack/androidx/releases/sqlite"),
    FileKit("FileKit", "filekit", "https://github.com/vinceglb/FileKit"),
    ComposeUnstyled("Compose Unstyled", "composeUnstyled", "https://composables.com/compose-unstyled"),
    ActivityCompose(
        "AndroidX Activity Compose",
        "androidx.activityCompose",
        "https://developer.android.com/jetpack/androidx/releases/activity",
        setOf(AppPlatform.Android),
    ),
    PdfBoxAndroid(
        "PdfBox-Android",
        "pdfboxAndroid",
        "https://github.com/TomRoush/PdfBox-Android",
        setOf(AppPlatform.Android),
    ),
    PdfBox("Apache PDFBox", "pdfbox", "https://pdfbox.apache.org", setOf(AppPlatform.Desktop)),
}

/** An [OpenSourceLibrary] with the version the app is built with. */
data class UsedLibrary(
    val library: OpenSourceLibrary,
    val version: String,
)
