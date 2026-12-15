package com.marcosanz.firmo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.inter_bold
import com.marcosanz.firmo.resources.inter_medium
import com.marcosanz.firmo.resources.inter_regular
import com.marcosanz.firmo.resources.inter_semibold
import com.marcosanz.firmo.resources.jetbrains_mono_medium
import org.jetbrains.compose.resources.Font

@Composable
private fun interFontFamily() = FontFamily(
    Font(Res.font.inter_regular, FontWeight.Normal),
    Font(Res.font.inter_medium, FontWeight.Medium),
    Font(Res.font.inter_semibold, FontWeight.SemiBold),
    Font(Res.font.inter_bold, FontWeight.Bold),
)

@Composable
private fun jetBrainsMonoFontFamily() = FontFamily(
    Font(Res.font.jetbrains_mono_medium, FontWeight.Medium),
)

private fun style(
    family: FontFamily,
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: TextUnit = 0.sp,
) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight,
    letterSpacing = letterSpacing,
)

/**
 * Design system type tokens mapped onto the Material 3 scale:
 * display-lg → displayLarge, display-lg-mobile → displayMedium, headline-lg → headlineLarge,
 * headline-md → headlineSmall/titleLarge, title-md → titleMedium, body-* → body*, label-* → label*.
 */
@Composable
internal fun firmoTypography(): Typography {
    val inter = interFontFamily()
    return Typography(
        displayLarge = style(inter, 40, 46, FontWeight.Bold, (-0.75).sp),
        displayMedium = style(inter, 32, 38, FontWeight.Bold, (-0.5).sp),
        displaySmall = style(inter, 28, 34, FontWeight.Bold, (-0.5).sp),
        headlineLarge = style(inter, 28, 34, FontWeight.Bold, (-0.5).sp),
        headlineMedium = style(inter, 24, 30, FontWeight.SemiBold, (-0.25).sp),
        headlineSmall = style(inter, 20, 26, FontWeight.SemiBold, (-0.25).sp),
        titleLarge = style(inter, 20, 26, FontWeight.SemiBold, (-0.25).sp),
        titleMedium = style(inter, 17, 22, FontWeight.SemiBold, (-0.1).sp),
        titleSmall = style(inter, 15, 20, FontWeight.SemiBold),
        bodyLarge = style(inter, 16, 24, FontWeight.Normal),
        bodyMedium = style(inter, 14, 20, FontWeight.Normal),
        bodySmall = style(inter, 12, 16, FontWeight.Normal),
        labelLarge = style(inter, 15, 20, FontWeight.SemiBold),
        labelMedium = style(inter, 13, 18, FontWeight.Medium),
        labelSmall = style(inter, 12, 16, FontWeight.Medium),
    )
}

/** Styles outside the Material 3 scale (JetBrains Mono for versions, counters and licenses). */
@Immutable
data class FirmoExtraTypography(
    val labelMono: TextStyle = TextStyle.Default,
)

@Composable
internal fun firmoExtraTypography() = FirmoExtraTypography(
    labelMono = style(jetBrainsMonoFontFamily(), 12, 16, FontWeight.Medium),
)

internal val LocalFirmoExtraTypography = staticCompositionLocalOf { FirmoExtraTypography() }
