package com.marcosanz.firmo.ui.files

import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
import io.github.vinceglb.filekit.PlatformFile
import java.io.File
import java.net.URI

/** Desktop: files dragged from Finder / Explorer / the Linux file manager, through AWT. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
actual fun rememberFileDropTarget(
    onHoverChange: (Boolean) -> Unit,
    onDrop: (List<PlatformFile>) -> Unit,
): Modifier? {
    val currentOnHoverChange by rememberUpdatedState(onHoverChange)
    val currentOnDrop by rememberUpdatedState(onDrop)
    // Remembered: replacing the target while a drag is in progress would lose its exit events.
    val target = remember {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) = currentOnHoverChange(true)

            override fun onExited(event: DragAndDropEvent) = currentOnHoverChange(false)

            override fun onEnded(event: DragAndDropEvent) = currentOnHoverChange(false)

            override fun onDrop(event: DragAndDropEvent): Boolean {
                currentOnHoverChange(false)
                val files = (event.dragData() as? DragData.FilesList)
                    ?.readFiles()
                    ?.mapNotNull { uri -> runCatching { PlatformFile(File(URI(uri)).path) }.getOrNull() }
                    .orEmpty()
                if (files.isEmpty()) return false
                currentOnDrop(files)
                return true
            }
        }
    }
    return remember(target) {
        Modifier.dragAndDropTarget(
            // Only file lists; the content itself is read on drop (some systems refuse it earlier).
            shouldStartDragAndDrop = { event -> event.dragData() is DragData.FilesList },
            target = target,
        )
    }
}
