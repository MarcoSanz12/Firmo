package com.marcosanz.firmo.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation 3 destinations. New routes must also be registered in the
 * `SavedStateConfiguration` used by `FirmoNavDisplay`.
 */
@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    @Serializable
    data object SignDocument : Route

    @Serializable
    data object MySignatures : Route

    /** Drawing pad to create a new saved signature. */
    @Serializable
    data object DrawSignature : Route

    @Serializable
    data object LegalInfo : Route
}
