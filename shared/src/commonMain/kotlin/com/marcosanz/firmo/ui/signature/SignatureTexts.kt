package com.marcosanz.firmo.ui.signature

import androidx.compose.runtime.Composable
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.months_short
import com.marcosanz.firmo.resources.signature_created
import com.marcosanz.firmo.resources.signature_default_name
import com.marcosanz.firmo.resources.signature_last_used
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** Custom name, or "Signature N" when the user has not named it. */
@Composable
fun Signature.displayName(): String = name ?: stringResource(Res.string.signature_default_name, number)

/** "Last used: 14 Dec 2026", or "Created: …" if the signature has never been used. */
@Composable
fun Signature.usageText(): String {
    val lastUsed = lastUsedAtMillis
    return if (lastUsed != null) {
        stringResource(Res.string.signature_last_used, formatShortDate(lastUsed))
    } else {
        stringResource(Res.string.signature_created, formatShortDate(createdAtMillis))
    }
}

/** Formats epoch millis as a short local date, e.g. "02 dic 2026". */
@Composable
fun formatShortDate(epochMillis: Long): String {
    val months = stringArrayResource(Res.array.months_short)
    val date = Instant.fromEpochMilliseconds(epochMillis)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    val month = months.getOrNull(date.month.number - 1).orEmpty()
    return "${date.day.toString().padStart(2, '0')} $month ${date.year}"
}
