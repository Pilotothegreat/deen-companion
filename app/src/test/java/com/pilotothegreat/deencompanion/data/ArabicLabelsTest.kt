// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The Arabic names the app shows must use Arabic letters. The Persian keheh (U+06A9) and yeh (U+06CC)
 * look the same but are other code points, and the app's Arabic fonts have no glyph for them: the
 * name of al-Kawthar once drew a dotted circle where the kaf belongs.
 */
class ArabicLabelsTest {

    /** Letters that exist in Persian, Urdu or Pashto but not in Arabic, and that look like Arabic ones. */
    private val persianOnly = setOf('ک', 'ی', 'گ', 'پ', 'چ', 'ژ', 'ھ', 'ہ', 'ے')

    private fun persianOnlyIn(text: String) = text.filter { it in persianOnly }.map { "U+%04X".format(it.code) }

    @Test fun noSurahNameHasAPersianOnlyLetter() {
        val surahs = Json.parseToJsonElement(File("src/main/assets/quran-ar.json").readText())
            .jsonObject.getValue("surahs").jsonArray
        assertEquals(114, surahs.size)
        surahs.forEach { surah ->
            val name = surah.jsonObject.getValue("name").jsonPrimitive.content
            assertTrue("surah name \"$name\" has ${persianOnlyIn(name)}", persianOnlyIn(name).isEmpty())
        }
    }

    @Test fun theSurahNameSourceHasNoPersianOnlyLetterEither() {
        val names = Json.parseToJsonElement(File("../scripts/quran/surahs.json").readText()).jsonArray
        assertEquals(114, names.size)
        names.forEach { surah ->
            val name = surah.jsonObject.getValue("name").jsonPrimitive.content
            assertTrue("surah name \"$name\" has ${persianOnlyIn(name)}", persianOnlyIn(name).isEmpty())
        }
    }

    /** Only the two letters that were mistaken for Arabic; a few Persian-only ones (g, p, ch) remain in city names. */
    @Test fun noCityNameHasAPersianKehehOrYeh() {
        val cities = Json.parseToJsonElement(File("src/main/assets/cities.json").readText())
            .jsonObject.getValue("cities").jsonArray
        cities.forEach { city ->
            val name = city.jsonArray[1].jsonPrimitive.content
            assertTrue("city name \"$name\" has a Persian keheh or yeh", name.none { it == 'ک' || it == 'ی' })
        }
    }
}
