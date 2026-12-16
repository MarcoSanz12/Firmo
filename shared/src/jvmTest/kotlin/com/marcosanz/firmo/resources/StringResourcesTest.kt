package com.marcosanz.firmo.resources

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Checks every translation against the English default: same keys (nothing silently falls back to
 * English), same format arguments (no crash or missing value) and a `format_locale` of its own
 * language.
 */
class StringResourcesTest {

    private val resourcesDir = File("src/commonMain/composeResources")

    /** Translated languages: every `values-xx` folder. */
    private val translations: List<String> = resourcesDir.listFiles()
        .orEmpty()
        .map { it.name }
        .filter { it.startsWith("values-") && resourcesDir.resolve("$it/strings.xml").isFile }
        .sorted()

    /**
     * Android's Java still reports Hebrew and Indonesian with their legacy codes (`iw`, `in`), while
     * desktop and iOS use the modern ones, so both folders exist and must stay identical.
     */
    private val legacyAliases = mapOf("values-iw" to "values-he", "values-in" to "values-id")

    /** Format argument such as `%1$s` or `%2$d`. */
    private val formatArgument = Regex("""%\d+\$[sd]""")

    @Test
    fun translationsAreFound() {
        assertTrue("values-es" in translations, "No translations found in ${resourcesDir.absolutePath}")
    }

    @Test
    fun everyLanguageHasTheSameKeysAsTheDefault() {
        val defaultKeys = keysOf("values")
        assertTrue(defaultKeys.isNotEmpty(), "No strings found in ${resourcesDir.absolutePath}/values")

        translations.forEach { folder ->
            val keys = keysOf(folder)
            assertEquals(emptySet(), defaultKeys - keys, "Missing in $folder")
            assertEquals(emptySet(), keys - defaultKeys, "Only in $folder (not in values)")
        }
    }

    /**
     * A string must use exactly the default's arguments. A plural's items may each drop some (the
     * "one" form often writes the number as a word) but never add one the code doesn't pass.
     */
    @Test
    fun formatArgumentsMatchTheDefault() {
        val defaultStrings = stringsOf("values")
        val defaultPlurals = pluralsOf("values")
        translations.forEach { folder ->
            stringsOf(folder).forEach { (name, text) ->
                val expected = defaultStrings[name]?.let(::argumentsOf) ?: return@forEach
                assertEquals(expected, argumentsOf(text), "Arguments of $name in $folder")
            }
            pluralsOf(folder).forEach { (name, items) ->
                val allowed = defaultPlurals[name].orEmpty().values.flatMap(::argumentsOf).toSet()
                items.forEach { (quantity, text) ->
                    val extra = argumentsOf(text) - allowed
                    assertEquals(emptySet(), extra, "Arguments of $name ($quantity) in $folder")
                }
                assertTrue("other" in items, "$name in $folder has no \"other\" quantity")
            }
        }
    }

    /**
     * `format_locale` must name the folder's own language (`values-pt` → `pt` or `pt-BR`), or dates
     * and numbers would come out in another language than the texts around them.
     */
    @Test
    fun formatLocaleMatchesEveryFolder() {
        assertEquals("en", formatLocaleOf("values"))
        translations.forEach { folder ->
            val language = (legacyAliases[folder] ?: folder).removePrefix("values-").replace("-r", "-")
            val formatLocale = formatLocaleOf(folder).orEmpty()
            assertTrue(
                formatLocale == language || formatLocale.startsWith("$language-"),
                "format_locale in $folder is \"$formatLocale\", expected $language",
            )
        }
    }

    @Test
    fun legacyLanguageFoldersAreIdenticalToTheModernOnes() {
        legacyAliases.forEach { (legacy, modern) ->
            val legacyFile = resourcesDir.resolve("$legacy/strings.xml")
            val modernFile = resourcesDir.resolve("$modern/strings.xml")
            if (!legacyFile.exists() && !modernFile.exists()) return@forEach
            assertEquals(modernFile.readText(), legacyFile.readText(), "$legacy must be a copy of $modern")
        }
    }

    private fun argumentsOf(text: String): Set<String> = formatArgument.findAll(text).map { it.value }.toSet()

    private fun formatLocaleOf(folder: String): String? = stringsOf(folder)["format_locale"]

    /** `type:name` of every string, plural and string array. */
    private fun keysOf(folder: String): Set<String> = elementsOf(folder)
        .map { "${it.tagName}:${it.getAttribute("name")}" }
        .toSet()

    private fun stringsOf(folder: String): Map<String, String> = elementsOf(folder)
        .filter { it.tagName == "string" }
        .associate { it.getAttribute("name") to it.textContent }

    /** Plural name → quantity → text. */
    private fun pluralsOf(folder: String): Map<String, Map<String, String>> = elementsOf(folder)
        .filter { it.tagName == "plurals" }
        .associate { plural ->
            val items = plural.getElementsByTagName("item")
            plural.getAttribute("name") to (0 until items.length)
                .map { items.item(it) as Element }
                .associate { it.getAttribute("quantity") to it.textContent }
        }

    private fun elementsOf(folder: String): List<Element> {
        val file = resourcesDir.resolve("$folder/strings.xml")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        val children = root.childNodes
        return (0 until children.length).mapNotNull { children.item(it) as? Element }
    }
}
