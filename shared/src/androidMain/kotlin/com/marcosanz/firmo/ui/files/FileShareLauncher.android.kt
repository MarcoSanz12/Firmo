package com.marcosanz.firmo.ui.files

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.rememberShareFileLauncher

/** Android share sheet through FileKit (it ships its own FileProvider for app files). */
@Composable
actual fun rememberFileShareLauncher(): ((PlatformFile) -> Unit)? {
    val launcher = rememberShareFileLauncher()
    return remember(launcher) { { file -> launcher.launch(file) } }
}
