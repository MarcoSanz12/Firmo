package com.marcosanz.firmo.feature.f00_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.feature.f00_home.HomeAction
import com.marcosanz.firmo.feature.f00_home.HomeState
import com.marcosanz.firmo.ui.theme.FirmoTheme

/** Landscape / desktop: brand on the left, actions on the right (`men_principal_landscape`). */
@Composable
internal fun HomeExpandedContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeBrand(
            expanded = true,
            modifier = Modifier.weight(1f).padding(end = spacing.lg),
        )
        HomeActions(
            signatureCount = state.signatureCount,
            onAction = onAction,
            spacing = spacing.md,
            iconCircleSize = 48.dp,
            iconSize = 24.dp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(widthDp = 896, heightDp = 400)
@Composable
private fun HomeExpandedContentPreview() {
    FirmoTheme {
        HomeExpandedContent(
            state = HomeState(signatureCount = 4, appVersion = "1.0.0"),
            onAction = {}
        )
    }
}
