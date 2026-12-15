package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * Pill with monospaced text: app version, counters, license tags…
 */
@Composable
fun FirmoTag(
    text: String,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = text,
            style = FirmoTheme.typography.labelMono,
            modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
        )
    }
}

@Preview
@Composable
private fun FirmoTagPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FirmoTag(text = "v1.0.0", modifier = Modifier.padding(16.dp))
        }
    }
}
