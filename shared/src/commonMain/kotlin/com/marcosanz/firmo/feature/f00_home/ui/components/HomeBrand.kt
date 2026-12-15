package com.marcosanz.firmo.feature.f00_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.app_name
import com.marcosanz.firmo.resources.home_tagline
import com.marcosanz.firmo.ui.components.FirmoAppMark
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeBrand(
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (expanded) spacing.md else spacing.sm),
    ) {
        FirmoAppMark(
            size = if (expanded) 56.dp else 48.dp,
            iconSize = if (expanded) 28.dp else 24.dp,
        )
        Column(
            modifier = Modifier.padding(top = if (expanded) 0.dp else spacing.sm),
            verticalArrangement = Arrangement.spacedBy(if (expanded) spacing.sm else spacing.xs),
        ) {
            Text(
                text = stringResource(Res.string.app_name),
                style = if (expanded) {
                    MaterialTheme.typography.displayLarge
                } else {
                    MaterialTheme.typography.displayMedium
                },
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(Res.string.home_tagline),
                style = if (expanded) {
                    MaterialTheme.typography.bodyLarge
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = if (expanded) 384.dp else 320.dp),
            )
        }
    }
}

@Preview
@Composable
private fun HomeBrandCompactPreview() {
    FirmoTheme {
        HomeBrand(expanded = false)
    }
}

@Preview
@Composable
private fun HomeBrandExpandedPreview() {
    FirmoTheme {
        HomeBrand(expanded = true)
    }
}
