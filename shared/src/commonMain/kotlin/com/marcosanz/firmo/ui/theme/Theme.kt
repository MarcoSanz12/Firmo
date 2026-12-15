package com.marcosanz.firmo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/**
 * Firmo's monochrome theme. Dynamic color (Material You) is intentionally not used
 * because the design is strictly black and white.
 *
 * @param darkTheme whether to use the dark color scheme; follows the system by default.
 */
@Composable
fun FirmoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalFirmoSpacing provides FirmoSpacing(),
        LocalFirmoExtraTypography provides firmoExtraTypography(),
        LocalFirmoExtraColors provides if (darkTheme) FirmoDarkExtraColors else FirmoLightExtraColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) FirmoDarkColorScheme else FirmoLightColorScheme,
            typography = firmoTypography(),
            shapes = FirmoShapes,
            content = content,
        )
    }
}

/** Access to the design system tokens that Material 3 does not cover. */
object FirmoTheme {
    val spacing: FirmoSpacing
        @Composable @ReadOnlyComposable get() = LocalFirmoSpacing.current

    val typography: FirmoExtraTypography
        @Composable @ReadOnlyComposable get() = LocalFirmoExtraTypography.current

    val colors: FirmoExtraColors
        @Composable @ReadOnlyComposable get() = LocalFirmoExtraColors.current
}

@Composable
private fun TypographySample() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(FirmoTheme.spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.sm),
        ) {
            Text("Display medium", style = MaterialTheme.typography.displayMedium)
            Text("Headline small", style = MaterialTheme.typography.headlineSmall)
            Text("Title medium", style = MaterialTheme.typography.titleMedium)
            Text("Body medium", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Body small",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text("v1.0.0 · label mono", style = FirmoTheme.typography.labelMono)
        }
    }
}

@Preview
@Composable
private fun FirmoThemeLightPreview() {
    FirmoTheme(darkTheme = false) { TypographySample() }
}

@Preview
@Composable
private fun FirmoThemeDarkPreview() {
    FirmoTheme(darkTheme = true) { TypographySample() }
}
