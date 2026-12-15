package com.marcosanz.firmo.feature.comingsoon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.marcosanz.firmo.ui.components.FirmoSmallIconButton
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_back
import com.marcosanz.firmo.resources.coming_soon_message
import com.marcosanz.firmo.resources.ic_chevron_left
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Temporary placeholder for routes that are not implemented yet.
 *
 * @param title name of the upcoming screen.
 * @param onBack invoked when the back button is pressed.
 */
@Composable
fun ComingSoonScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(spacing.pageMargin)) {
            FirmoSmallIconButton(
                icon = painterResource(Res.drawable.ic_chevron_left),
                contentDescription = stringResource(Res.string.action_back),
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart),
            )
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(Res.string.coming_soon_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun ComingSoonScreenPreview() {
    FirmoTheme {
        ComingSoonScreen(title = "Mis firmas", onBack = {})
    }
}
