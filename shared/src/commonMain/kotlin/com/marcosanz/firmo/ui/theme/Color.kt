package com.marcosanz.firmo.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colors outside the Material 3 scheme: the amber accent of the favorite signature
 * and the blue signature ink.
 */
@Immutable
data class FirmoExtraColors(
    val favoriteContainer: Color,
    val favoriteBorder: Color,
    val favoriteDisableBorder : Color,
    val favoriteThumbnailBorder: Color,
    val favoriteBadge: Color,
    val onFavoriteBadge: Color,
    val inkBlue: Color,
)

internal val FirmoLightExtraColors = FirmoExtraColors(
    favoriteContainer = Color(0xFFFFFBEB), // amber-50
    favoriteBorder = Color(0xFFFBBF24), // amber-400
    favoriteDisableBorder = Color(0xFF18181B),
    favoriteThumbnailBorder = Color(0xFFFCD34D), // amber-300
    favoriteBadge = Color(0xFFFBBF24),
    onFavoriteBadge = Color(0xFF0A0A0A),
    inkBlue = Color(0xFF1D4ED8), // blue-700
)

internal val FirmoDarkExtraColors = FirmoExtraColors(
    favoriteContainer = Color(0xFF211008), // amber-950 at 40% over the dark surface
    favoriteBorder = Color(0xFFFBBF24),
    favoriteDisableBorder = Color(0xFFE4E4E7),
    favoriteThumbnailBorder = Color(0x80FBBF24), // amber-400 at 50%
    favoriteBadge = Color(0xFFFBBF24),
    onFavoriteBadge = Color(0xFF0A0A0A),
    inkBlue = Color(0xFF60A5FA), // blue-400
)

internal val LocalFirmoExtraColors = staticCompositionLocalOf { FirmoLightExtraColors }

/**
 * Monochrome palette of the "Firmo - Sign PDF" design system (Stitch).
 * Red is reserved for destructive confirmations only.
 */
internal val FirmoLightColorScheme = lightColorScheme(
    primary = Color(0xFF0A0A0A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFE4E4E7),
    inversePrimary = Color(0xFFFAFAFA),
    secondary = Color(0xFF18181B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF0A0A0A),
    tertiary = Color(0xFF18181B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4F4F5),
    onTertiaryContainer = Color(0xFF0A0A0A),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0A0A0A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF52525B),
    surfaceTint = Color.Transparent,
    surfaceDim = Color(0xFFE4E4E7),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF4F4F5),
    surfaceContainerHigh = Color(0xFFE4E4E7),
    surfaceContainerHighest = Color(0xFFD4D4D8),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFFE4E4E7),
    inverseSurface = Color(0xFF18181B),
    inverseOnSurface = Color(0xFFFAFAFA),
    scrim = Color(0xFF000000),
)

internal val FirmoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFAFAFA),
    onPrimary = Color(0xFF0A0A0A),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFF4F4F5),
    inversePrimary = Color(0xFF0A0A0A),
    secondary = Color(0xFFE4E4E7),
    onSecondary = Color(0xFF0A0A0A),
    secondaryContainer = Color(0xFF27272A),
    onSecondaryContainer = Color(0xFFFAFAFA),
    tertiary = Color(0xFFE4E4E7),
    onTertiary = Color(0xFF0A0A0A),
    tertiaryContainer = Color(0xFF27272A),
    onTertiaryContainer = Color(0xFFFAFAFA),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = Color(0xFF09090B),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF09090B),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF27272A),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceTint = Color.Transparent,
    surfaceDim = Color(0xFF09090B),
    surfaceBright = Color(0xFF27272A),
    surfaceContainerLowest = Color(0xFF09090B),
    surfaceContainerLow = Color(0xFF18181B),
    surfaceContainer = Color(0xFF18181B),
    surfaceContainerHigh = Color(0xFF27272A),
    surfaceContainerHighest = Color(0xFF3F3F46),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFF27272A),
    inverseSurface = Color(0xFFFAFAFA),
    inverseOnSurface = Color(0xFF18181B),
    scrim = Color(0xFF000000),
)
