package com.marcosanz.firmo.ui.signature

import androidx.compose.runtime.Composable
import com.marcosanz.firmo.core.format.rememberLocalizedFormatter
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.signature_created
import com.marcosanz.firmo.resources.signature_default_name
import com.marcosanz.firmo.resources.signature_last_used
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** Custom name, or "Signature N" when the user has not named it. */
@Composable
fun Signature.displayName(): String = name ?: stringResource(Res.string.signature_default_name, number)

/** "Last used: Dec 14, 2026", or "Created: …" if the signature has never been used. */
@Composable
fun Signature.usageText(): String {
    val lastUsed = lastUsedAtMillis
    return if (lastUsed != null) {
        stringResource(Res.string.signature_last_used, formatShortDate(lastUsed))
    } else {
        stringResource(Res.string.signature_created, formatShortDate(createdAtMillis))
    }
}

/**
 * Formats epoch millis as a medium local date in the current language, using the platform's
 * locale data: "2 dic 2026" (Spanish), "Dec 2, 2026" (English), "2026年12月2日" (Japanese)…
 */
@Composable
fun formatShortDate(epochMillis: Long): String {
    val date = Instant.fromEpochMilliseconds(epochMillis)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    return rememberLocalizedFormatter().mediumDate(date.year, date.month.number, date.day)
}
