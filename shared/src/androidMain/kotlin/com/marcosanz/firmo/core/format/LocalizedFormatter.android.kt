package com.marcosanz.firmo.core.format

import android.text.format.DateFormat
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Android: java.time and ICU patterns (`DateFormat.getBestDateTimePattern`). */
internal actual fun localizedFormatter(languageTag: String): LocalizedFormatter =
    AndroidLocalizedFormatter(Locale.forLanguageTag(languageTag))

private class AndroidLocalizedFormatter(private val locale: Locale) : LocalizedFormatter {

    private val mediumDateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)

    // Best "year + full month" pattern for the language, e.g. "MMMM 'de' y" or "y年M月".
    private val monthYearFormat = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "yMMMM"), locale)

    override fun mediumDate(year: Int, month: Int, day: Int): String =
        LocalDate.of(year, month, day).format(mediumDateFormat)

    override fun monthYear(year: Int, month: Int): String =
        LocalDate.of(year, month, 1).format(monthYearFormat)

    override fun decimal(value: Double, fractionDigits: Int): String =
        NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }.format(value)
}
