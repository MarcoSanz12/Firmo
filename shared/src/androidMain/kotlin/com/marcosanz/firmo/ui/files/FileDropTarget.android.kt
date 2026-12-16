package com.marcosanz.firmo.ui.files

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.vinceglb.filekit.PlatformFile

/** Android: not supported yet (would need cross-app drag permissions); the file picker is used. */
@Composable
actual fun rememberFileDropTarget(
    onHoverChange: (Boolean) -> Unit,
    onDrop: (List<PlatformFile>) -> Unit,
): Modifier? = null
