// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.quran

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

/** A surah found by name, against the names the app really ships (not a stub). */
class SurahNamesTest {

    private val names: List<Pair<String, String>> =
        Json.parseToJsonElement(File("src/main/assets/quran-ar.json").readText())
            .jsonObject.getValue("surahs").jsonArray
            .map { it.jsonObject.getValue("transliteration").jsonPrimitive.content to it.jsonObject.getValue("name").jsonPrimitive.content }

    private fun find(name: String) = SurahNames.find(name, names)

    @Test fun theNamesPeopleTypeResolve() {
        assertEquals(2, find("al baqarah"))
        assertEquals(2, find("baqarah"))
        assertEquals(2, find("Al-Baqarah"))
        assertEquals(2, find("al-baqarah"))
        assertEquals(114, find("an nas"))
        assertEquals(114, find("an-nas"))
        assertEquals(114, find("nas"))
        assertEquals(36, find("ya sin"))
        assertEquals(36, find("ya-sin"))
        assertEquals(36, find("yaseen"))
        assertEquals(1, find("al fatihah"))
        assertEquals(18, find("kahf"))
        assertEquals(112, find("al ikhlas"))
        assertEquals(55, find("ar rahman"))
    }

    @Test fun theArabicNamesResolve() {
        assertEquals(2, find("البقرة"))
        assertEquals(2, find("بقرة"))
        assertEquals(114, find("الناس"))
        assertEquals(36, find("ياسين"))
    }

    @Test fun everyShippedNameFindsItsOwnSurah() {
        names.forEachIndexed { index, (english, arabic) ->
            // Two letters is below the floor for a name, and "Sad" and "Qaf" are not that short.
            assertEquals(english, index + 1, find(english))
            if (QuranQuery.fold(arabic).length >= 3) assertEquals(arabic, index + 1, find(arabic))
        }
    }

    @Test fun somethingThatIsNoSurahIsNone() {
        assertNull(find("banana"))
        assertNull(find("al"))
    }
}
