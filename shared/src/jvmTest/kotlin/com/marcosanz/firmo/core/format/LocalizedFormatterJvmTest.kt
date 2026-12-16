package com.marcosanz.firmo.core.format

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The desktop formatter follows each language's conventions (JDK CLDR data). */
class LocalizedFormatterJvmTest {

    @Test
    fun mediumDateUsesTheLanguageOrderAndMonthNames() {
        assertEquals("Dec 2, 2026", localizedFormatter("en-US").mediumDate(2026, 12, 2))
        assertEquals("2 dic 2026", localizedFormatter("es-ES").mediumDate(2026, 12, 2))
    }

    @Test
    fun monthYearIsLocalized() {
        assertEquals("December 2026", localizedFormatter("en").monthYear(2026, 12))
        assertEquals("diciembre de 2026", localizedFormatter("es").monthYear(2026, 12))
        assertTrue(localizedFormatter("ja").monthYear(2026, 12).contains("2026年12月"))
    }

    @Test
    fun decimalUsesTheLanguageSeparator() {
        assertEquals("1.5", localizedFormatter("en").decimal(1.46, 1))
        assertEquals("1,5", localizedFormatter("es").decimal(1.46, 1))
        assertEquals("245", localizedFormatter("es").decimal(245.0, 0))
    }
}
