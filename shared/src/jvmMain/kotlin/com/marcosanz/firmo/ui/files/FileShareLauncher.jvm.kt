package com.marcosanz.firmo.ui.files

import androidx.compose.runtime.Composable
import io.github.vinceglb.filekit.PlatformFile

/** Desktop has no share sheet: the "Share" action is hidden and "Save" is used instead. */
@Composable
actual fun rememberFileShareLauncher(): ((PlatformFile) -> Unit)? = null
