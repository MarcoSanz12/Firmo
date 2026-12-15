package com.marcosanz.firmo.feature.f00_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.feature.f00_home.HomeAction
import com.marcosanz.firmo.feature.f00_home.HomeState
import com.marcosanz.firmo.ui.theme.FirmoTheme

/** Portrait: brand on top, actions below (`men_principal`). */
@Composable
internal fun HomeCompactContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xl),
    ) {
        HomeBrand(expanded = false)
        HomeActions(
            signatureCount = state.signatureCount,
            onAction = onAction,
            spacing = spacing.sm,
            iconCircleSize = 44.dp,
            iconSize = 22.dp,
        )
    }
}

@Preview
@Composable
private fun HomeCompactContentPreview() {
    FirmoTheme {
        HomeCompactContent(
            state = HomeState(signatureCount = 4, appVersion = "1.0.0"),
            onAction = {}
        )
    }
}
