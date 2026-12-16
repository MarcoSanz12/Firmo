package com.marcosanz.firmo.resources

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Every language must translate every string, so nothing silently falls back to English. */
class StringResourcesTest {

    private val resourcesDir = File("src/commonMain/composeResources")

    /** Translated languages, by resource folder. */
    private val translations = listOf("values-es")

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

    @Test
    fun stringArraysHaveTheSameLengthInEveryLanguage() {
        val defaultArrays = arraySizesOf("values")
        translations.forEach { folder ->
            assertEquals(defaultArrays, arraySizesOf(folder), "String arrays differ in $folder")
        }
    }

    /**
     * `format_locale` must name the folder's own language (`values-pt-rBR` → `pt-BR`), or dates and
     * numbers would come out in another language than the texts around them.
     */
    @Test
    fun formatLocaleMatchesEveryFolder() {
        assertEquals("en", formatLocaleOf("values"))
        translations.forEach { folder ->
            val expected = folder.removePrefix("values-").replace("-r", "-")
            assertEquals(expected, formatLocaleOf(folder), "format_locale in $folder")
        }
    }

    private fun formatLocaleOf(folder: String): String? = elementsOf(folder)
        .firstOrNull { it.tagName == "string" && it.getAttribute("name") == "format_locale" }
        ?.textContent

    /** `type:name` of every string, plural and string array. */
    private fun keysOf(folder: String): Set<String> = elementsOf(folder)
        .map { "${it.tagName}:${it.getAttribute("name")}" }
        .toSet()

    private fun arraySizesOf(folder: String): Map<String, Int> = elementsOf(folder)
        .filter { it.tagName == "string-array" }
        .associate { it.getAttribute("name") to it.getElementsByTagName("item").length }

    private fun elementsOf(folder: String): List<Element> {
        val file = resourcesDir.resolve("$folder/strings.xml")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        val children = root.childNodes
        return (0 until children.length).mapNotNull { children.item(it) as? Element }
    }
}
