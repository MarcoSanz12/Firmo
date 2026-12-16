package com.marcosanz.firmo.ui.files

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.vinceglb.filekit.PlatformFile

/**
 * Returns a modifier that lets the user drop files from the operating system (e.g. from the file
 * manager) onto the element, or `null` on platforms without file drag and drop (mobile), so
 * callers can hide their "drop a file here" hints there.
 *
 * @param onHoverChange `true` while files are dragged over the element, `false` when they leave
 *   it or are dropped.
 * @param onDrop the dropped files, never empty.
 */
@Composable
expect fun rememberFileDropTarget(
    onHoverChange: (Boolean) -> Unit,
    onDrop: (List<PlatformFile>) -> Unit,
): Modifier?
