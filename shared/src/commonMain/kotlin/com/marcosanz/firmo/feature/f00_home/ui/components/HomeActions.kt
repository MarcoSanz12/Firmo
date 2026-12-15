package com.marcosanz.firmo.feature.f00_home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.feature.f00_home.HomeAction
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.home_my_signatures_subtitle
import com.marcosanz.firmo.resources.home_my_signatures_title
import com.marcosanz.firmo.resources.home_sign_document_subtitle
import com.marcosanz.firmo.resources.home_sign_document_title
import com.marcosanz.firmo.resources.ic_edit_document
import com.marcosanz.firmo.resources.ic_gesture
import com.marcosanz.firmo.ui.components.FirmoActionCard
import com.marcosanz.firmo.ui.components.FirmoActionCardVariant
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeActions(
    signatureCount: Int,
    onAction: (HomeAction) -> Unit,
    spacing: Dp,
    iconCircleSize: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        FirmoActionCard(
            title = stringResource(Res.string.home_sign_document_title),
            subtitle = stringResource(Res.string.home_sign_document_subtitle),
            icon = painterResource(Res.drawable.ic_edit_document),
            onClick = { onAction(HomeAction.OnSignDocumentClick) },
            variant = FirmoActionCardVariant.Primary,
            iconCircleSize = iconCircleSize,
            iconSize = iconSize,
        )
        FirmoActionCard(
            title = stringResource(Res.string.home_my_signatures_title),
            subtitle = stringResource(Res.string.home_my_signatures_subtitle, signatureCount),
            icon = painterResource(Res.drawable.ic_gesture),
            onClick = { onAction(HomeAction.OnMySignaturesClick) },
            variant = FirmoActionCardVariant.Secondary,
            iconCircleSize = iconCircleSize,
            iconSize = iconSize,
        )
    }
}

@Preview
@Composable
private fun HomeActionsPreview() {
    FirmoTheme {
        HomeActions(
            signatureCount = 4,
            onAction = {},
            spacing = 8.dp,
            iconCircleSize = 44.dp,
            iconSize = 22.dp,
        )
    }
}
