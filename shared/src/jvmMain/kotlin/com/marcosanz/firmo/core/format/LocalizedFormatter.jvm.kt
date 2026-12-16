package com.marcosanz.firmo.core.format

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Desktop: java.time with the JDK's CLDR data (localized patterns need JDK 19+; the app uses 21). */
internal actual fun localizedFormatter(languageTag: String): LocalizedFormatter =
    JvmLocalizedFormatter(Locale.forLanguageTag(languageTag))

private class JvmLocalizedFormatter(private val locale: Locale) : LocalizedFormatter {

    private val mediumDateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    private val monthYearFormat = DateTimeFormatter.ofLocalizedPattern("yMMMM").withLocale(locale)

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
