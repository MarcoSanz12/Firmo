package com.marcosanz.firmo.core.format

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.format_locale
import org.jetbrains.compose.resources.stringResource

/**
 * Dates and numbers formatted by the platform (CLDR / ICU data on Android and desktop, Foundation
 * on iOS), so every language gets its own order, month names, separators and digits without
 * translating anything.
 */
interface LocalizedFormatter {
    /** Medium date: "2 dic 2026", "Dec 2, 2026", "2026年12月2日"… [month] is 1–12. */
    fun mediumDate(year: Int, month: Int, day: Int): String

    /** Month and year: "diciembre de 2026", "December 2026", "2026年12月"… [month] is 1–12. */
    fun monthYear(year: Int, month: Int): String

    /** [value] with exactly [fractionDigits] decimals and the language's separators: "1,5", "1.5"… */
    fun decimal(value: Double, fractionDigits: Int): String
}

/** Creates the platform [LocalizedFormatter] for a BCP 47 [languageTag] (e.g. `es-ES`). */
internal expect fun localizedFormatter(languageTag: String): LocalizedFormatter

/**
 * Remembers a [LocalizedFormatter] in the language the UI strings are shown in.
 *
 * Formats follow the language of the resources actually used (`format_locale` in each
 * `values-xx/strings.xml`), not blindly the device: on a device in a language the app doesn't
 * translate, texts fall back to English, and so do dates, instead of mixing languages.
 *
 * - A bare language (`en`, `de`): when the device speaks it, its region is kept (en-US vs en-GB).
 * - A specific variant (`pt-BR`, `zh-Hans`, `sr-Latn`): used as is, because the folder serves every
 *   variant of the language with that one (a Cyrillic Serbian device still reads Latin texts, so
 *   its dates must be Latin too).
 */
@Composable
fun rememberLocalizedFormatter(): LocalizedFormatter {
    val resourcesTag = stringResource(Res.string.format_locale)
    val device = LocalLocale.current
    val tag = when {
        '-' in resourcesTag -> resourcesTag
        device.language == resourcesTag -> device.toLanguageTag()
        else -> resourcesTag
    }
    return remember(tag) { localizedFormatter(tag) }
}
