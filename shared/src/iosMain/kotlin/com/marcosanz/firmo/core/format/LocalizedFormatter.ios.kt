package com.marcosanz.firmo.core.format

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle

/** iOS: Foundation formatters (same CLDR data the system uses). */
internal actual fun localizedFormatter(languageTag: String): LocalizedFormatter =
    IosLocalizedFormatter(NSLocale(localeIdentifier = languageTag.replace('-', '_')))

private class IosLocalizedFormatter(private val locale: NSLocale) : LocalizedFormatter {

    // Gregorian, like the dates stored by the app (an app locale may default to another calendar).
    private val calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)

    private val mediumDateFormat = NSDateFormatter().apply {
        locale = this@IosLocalizedFormatter.locale
        calendar = this@IosLocalizedFormatter.calendar
        dateStyle = NSDateFormatterMediumStyle
        timeStyle = NSDateFormatterNoStyle
    }

    private val monthYearFormat = NSDateFormatter().apply {
        locale = this@IosLocalizedFormatter.locale
        calendar = this@IosLocalizedFormatter.calendar
        setLocalizedDateFormatFromTemplate("yMMMM")
    }

    override fun mediumDate(year: Int, month: Int, day: Int): String =
        mediumDateFormat.stringFromDate(date(year, month, day))

    override fun monthYear(year: Int, month: Int): String =
        monthYearFormat.stringFromDate(date(year, month, 1))

    override fun decimal(value: Double, fractionDigits: Int): String =
        NSNumberFormatter().apply {
            locale = this@IosLocalizedFormatter.locale
            numberStyle = NSNumberFormatterDecimalStyle
            minimumFractionDigits = fractionDigits.toULong()
            maximumFractionDigits = fractionDigits.toULong()
        }.stringFromNumber(NSNumber(double = value)) ?: value.toString()

    private fun date(year: Int, month: Int, day: Int): NSDate {
        val components = NSDateComponents().apply {
            this.year = year.toLong()
            this.month = month.toLong()
            this.day = day.toLong()
            hour = 12 // Midday: never shifts to another day across time zones.
        }
        return calendar.dateFromComponents(components) ?: NSDate()
    }
}
