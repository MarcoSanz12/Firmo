package com.marcosanz.firmo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * Pill-shaped tab selector with equally wide options (the design's segmented tabs). The selected
 * option is filled with the primary color.
 *
 * @param options labels, in order.
 * @param selectedIndex index of the selected option in [options].
 * @param description accessibility label of the whole group.
 */
@Composable
fun FirmoSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = scheme.surfaceContainer,
        border = BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.xs)
                .semantics { contentDescription = description }
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val container by animateColorAsState(if (selected) scheme.primary else scheme.surfaceContainer)
                val content by animateColorAsState(if (selected) scheme.onPrimary else scheme.onSurfaceVariant)
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = content,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(container)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                        .padding(horizontal = spacing.sm, vertical = spacing.sm),
                )
            }
        }
    }
}

@Preview
@Composable
private fun FirmoSegmentedControlPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            var selected by remember { mutableIntStateOf(0) }
            FirmoSegmentedControl(
                options = listOf("Acerca de la app", "Aviso y privacidad"),
                selectedIndex = selected,
                onSelect = { selected = it },
                description = "Secciones",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
