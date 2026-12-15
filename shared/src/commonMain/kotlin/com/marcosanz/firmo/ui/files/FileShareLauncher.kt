package com.marcosanz.firmo.ui.files

import androidx.compose.runtime.Composable
import io.github.vinceglb.filekit.PlatformFile

/**
 * Returns a function that opens the system share sheet for a file, or `null` on platforms
 * without one (desktop), so callers can hide their "Share" action there.
 */
@Composable
expect fun rememberFileShareLauncher(): ((PlatformFile) -> Unit)?
