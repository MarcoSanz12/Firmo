package com.marcosanz.firmo.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoMotion

/**
 * Screen transitions of the app, with the design system's motion tokens:
 * - [sharedAxis]: default for every screen. The new screen slides in a short distance while
 *   fading in, the old one slides the other way while fading out (Material "shared axis X").
 *   Distances are fixed in dp, so it feels the same on a phone and on a wide desktop window.
 * - [riseIn] / [sinkOut]: one-off tasks (drawing a signature) rise from below over the current
 *   screen and sink back when closed.
 */
@Immutable
internal class FirmoNavTransitions(density: Density, layoutDirection: LayoutDirection) {

    private val axisOffsetPx = with(density) { 30.dp.roundToPx() }
    private val riseOffsetPx = with(density) { 40.dp.roundToPx() }

    /** +1 when "forward" is towards the left of the screen (LTR), -1 in RTL. */
    private val forwardSign = if (layoutDirection == LayoutDirection.Ltr) 1 else -1

    private val enterSpec = tween<Float>(FirmoMotion.SURFACE_ENTER, easing = FirmoMotion.SurfaceEnterEasing)
    private val exitSpec = tween<Float>(FirmoMotion.SURFACE_EXIT, easing = FirmoMotion.SurfaceExitEasing)

    /**
     * Shared axis X. [forward] when opening a screen, `false` when going back (also with the
     * predictive back gesture, which plays it following the finger).
     */
    fun sharedAxis(forward: Boolean): ContentTransform {
        val direction = if (forward) forwardSign else -forwardSign
        val enter = slideInHorizontally(
            tween(FirmoMotion.SURFACE_ENTER, easing = FirmoMotion.SurfaceEnterEasing),
        ) { direction * axisOffsetPx } + fadeIn(enterSpec)
        val exit = slideOutHorizontally(
            tween(FirmoMotion.SURFACE_EXIT, easing = FirmoMotion.SurfaceExitEasing),
        ) { -direction * axisOffsetPx } + fadeOut(exitSpec)
        return enter togetherWith exit
    }

    /**
     * Opens a one-off task: rises from below over the current screen, which recedes slightly
     * (stays visible underneath instead of disappearing).
     */
    fun riseIn(): ContentTransform {
        val enter = slideInVertically(
            tween(FirmoMotion.SURFACE_ENTER, easing = FirmoMotion.SurfaceEnterEasing),
        ) { riseOffsetPx } + fadeIn(enterSpec)
        return enter togetherWith scaleOut(enterSpec, targetScale = RECEDED_SCALE)
    }

    /** Closes a one-off task: it sinks and fades out on top of the screen underneath. */
    fun sinkOut(): ContentTransform = ContentTransform(
        targetContentEnter = scaleIn(exitSpec, initialScale = RECEDED_SCALE),
        initialContentExit = slideOutVertically(
            tween(FirmoMotion.SURFACE_EXIT, easing = FirmoMotion.SurfaceExitEasing),
        ) { riseOffsetPx } + fadeOut(exitSpec),
        // The closing task stays above the screen it reveals.
        targetContentZIndex = -1f,
    )

    private companion object {
        /** Scale of the screen left underneath a one-off task. */
        const val RECEDED_SCALE = 0.97f
    }
}

/** Remembers the [FirmoNavTransitions] for the current density and layout direction. */
@Composable
internal fun rememberFirmoNavTransitions(): FirmoNavTransitions {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    return remember(density, layoutDirection) { FirmoNavTransitions(density, layoutDirection) }
}
