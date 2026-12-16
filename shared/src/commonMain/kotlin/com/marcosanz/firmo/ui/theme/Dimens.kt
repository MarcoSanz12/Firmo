package com.marcosanz.firmo.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Design system spacing scale (4/8 dp grid). */
@Immutable
data class FirmoSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val section: Dp = 40.dp,
    val pageMargin: Dp = 20.dp,
)

internal val LocalFirmoSpacing = staticCompositionLocalOf { FirmoSpacing() }

/**
 * Corner radii: sm 8 → extraSmall, DEFAULT 12 → small, md 16 → medium, lg 20 → large, xl 24 → extraLarge.
 * Use `CircleShape` for pills.
 */
internal val FirmoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Motion durations (milliseconds) and easings of the design system. */
object FirmoMotion {
    const val STATE_CHANGE = 120
    const val SURFACE_ENTER = 220
    const val SURFACE_EXIT = 150

    /** Elements entering the screen: fast start, gentle stop (`cubic-bezier(0.2, 0, 0, 1)`). */
    val SurfaceEnterEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Elements leaving the screen: gentle start, fast end (`cubic-bezier(0.3, 0, 1, 1)`). */
    val SurfaceExitEasing: Easing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
}
