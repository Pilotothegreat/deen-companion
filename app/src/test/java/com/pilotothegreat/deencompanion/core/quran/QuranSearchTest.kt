// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.quran

import com.pilotothegreat.deencompanion.core.text.ArabicText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Arabic search against the real bundled text.
 *
 * The mushaf is written in the Uthmani spelling, with a dagger alef where everyone else writes an alef
 * and a waw where everyone else writes one for the long a of الصلاة. People type the ordinary spelling,
 * so the search index and the query are both reduced to a skeleton. The skeleton is search-only: the text
 * on screen is never touched, and QuranTextIntegrityTest still pins it byte for byte.
 */
class QuranSearchTest {

    private val surahs = Json.parseToJsonElement(File("src/main/assets/quran-ar.json").readText())
        .jsonObject.getValue("surahs").jsonArray

    /** Every ayah with its address, in mushaf order, and its two search keys. */
    private val index: List<Pair<String, Pair<String, String>>> = surahs.flatMapIndexed { s, surah ->
        surah.jsonObject.getValue("verses").jsonArray.mapIndexed { a, verse ->
            "${s + 1}:${a + 1}" to ArabicText.indexKeys(verse.jsonPrimitive.content)
        }
    }

    private fun matches(keys: Pair<String, String>, key: String) = key.isNotEmpty() && (keys.first.contains(key) || keys.second.contains(key))

    /** The ayahs a typed query finds, as the search field would read it. */
    private fun find(query: String): List<String> {
        val key = ArabicText.searchKey(QuranQuery.parse(query, { 300 }, { null }).text)
        return index.filter { matches(it.second, key) }.map { it.first }
    }

    @Test fun theRealTextIsFullyIndexed() {
        assertEquals(6236, index.size)
    }

    @Test fun thirtyCommonWordsInTheirOrdinarySpellingFindAyahs() {
        val words = listOf(
            "الصلاة", "الزكاة", "الحياة", "الكتاب", "العالمين", "السماوات", "إبراهيم", "القرآن", "الرحمن", "الرحيم",
            "الله", "الإنسان", "الآخرة", "الدنيا", "موسى", "عيسى", "مريم", "الملائكة", "النبيين", "المؤمنين",
            "الجنة", "النار", "القيامة", "المستقيم", "السماء", "الأرض", "شيئا", "آياتنا", "إسماعيل", "الشيطان",
            "الصابرين", "التوراة", "الإنجيل", "مؤمنين", "رحمة", "قوة", "الربا", "أدراك", "مولاكم", "يا أيها الذين آمنوا", "لا إله إلا الله",
        )
        assertTrue(words.size >= 30)
        val missing = words.filter { find(it).isEmpty() }
        assertTrue("no ayah for: $missing", missing.isEmpty())
    }

    @Test fun theWordsPeopleMissedBeforeAreInTheAyahsTheyBelongTo() {
        assertTrue("2:3" in find("الصلاة"))
        assertTrue("2:2" in find("الكتاب"))
        assertTrue("1:2" in find("العالمين"))
        assertTrue("2:124" in find("إبراهيم"))
        assertTrue("2:117" in find("السماوات"))
        assertTrue("2:86" in find("الحياة"))
        assertTrue("2:185" in find("القرآن"))
        assertTrue("2:275" in find("الربا"))
    }

    @Test fun aWholePhraseIsFoundInOneAyah() {
        assertTrue("1:2" in find("الحمد لله رب العالمين"))
        assertTrue("2:255" in find("الله لا إله إلا هو الحي القيوم"))
        assertEquals(listOf("2:201"), find("ربنا آتنا في الدنيا حسنة"))
    }

    /** A word and the shorter word it contains must be different searches: the first finds fewer ayahs. */
    @Test fun aLongerWordIsNotTheSameSearchAsTheShorterOne() {
        val pairs = listOf(
            "آمن" to "من", "كتاب" to "كتب", "أول" to "ول", "أخذ" to "خذ",
            "إله" to "له", "سأل" to "سل", "يئس" to "يس", "قوة" to "قه", "ابن" to "بن",
        )
        // قال and قل are two words, not one inside the other: neither is the other's set.
        assertTrue(find("قال").toSet() != find("قل").toSet())
        pairs.forEach { (specific, general) ->
            val few = find(specific).toSet()
            val many = find(general).toSet()
            assertTrue("$specific ${few.size} should find fewer than $general ${many.size}", few.size < many.size)
            assertTrue("$specific should not be the same set as $general", few != many)
        }
        assertTrue("آمن ${find("آمن").size}", find("آمن").size < 600)
        assertTrue("أول ${find("أول").size}", find("أول").size < 600)
    }

    @Test fun aWordIsNotFoundInsideOtherWordsThatSharedItsConsonants() {
        // These ayahs have من in the words مِن and الرحمن and مِنهَا, and no آمن.
        val iman = find("آمن")
        listOf("1:1", "1:3", "2:2").forEach { assertFalse("$it has no آمن", it in iman) }
        assertTrue("2:285" in iman)
        assertTrue("اللَّه ${find("الله").size}", find("الله").size < 1800)
        assertTrue("إله ${find("إله").size}", find("إله").size < 400)
        assertTrue("قوة ${find("قوة").size}", find("قوة").size < 100)
    }

    @Test fun shortCommonWordsAreWordsToo() {
        listOf("لا", "ما", "إن", "أن", "إذا", "جاء").forEach { word ->
            assertTrue("$word should find ayahs", find(word).isNotEmpty())
        }
    }

    @Test fun aHamzaThatOnlySeatsAnAlefIsReadThroughButAFinalOneIsKept() {
        // ءامن / آمن, القرءان / القرآن, and شيئا (final alef after the hamza: the hamza stays).
        assertEquals(find("آمن"), find("ءامن"))
        assertTrue("2:185" in find("القرءان"))
        assertTrue("2:185" in find("القرآن"))
        assertTrue("شيئا ${find("شيئا").size}", find("شيئا").size > 50)
    }

    @Test fun theSkeletonDoesNotMakeEverythingMatch() {
        // A word that is in few ayahs stays in few: the skeleton widens a match, it does not dissolve it.
        assertTrue(find("إبراهيم").size < 100)
        assertTrue(find("الزكاة").size < 100)
        assertTrue(find("بسم الله الرحمن الرحيم").size < 20)
    }

    @Test fun theUthmaniSpellingStillFindsItself() {
        assertTrue("2:3" in find("ٱلصَّلَوٰةَ"))
        assertTrue("1:2" in find("ٱلۡعَٰلَمِينَ"))
    }

    @Test fun textCopiedFromTheMushafFindsItsOwnAyah() {
        // Every ayah, pasted whole into the search field, must still be found inside itself.
        val lost = mutableListOf<String>()
        surahs.forEachIndexed { s, surah ->
            surah.jsonObject.getValue("verses").jsonArray.forEachIndexed { a, verse ->
                val text = verse.jsonPrimitive.content
                val key = ArabicText.searchKey(QuranQuery.parse(text, { 300 }, { null }).text)
                if (!matches(ArabicText.indexKeys(text), key)) lost += "${s + 1}:${a + 1}"
            }
        }
        assertTrue("${lost.size} ayahs lose themselves, first: ${lost.take(5)}", lost.isEmpty())
    }

    @Test fun uthmaniWordsCopiedFromTheMushafStillFindTheirAyah() {
        listOf("إِبۡرَٰهِـۧمَ" to "2:124", "ٱلتَّوۡرَىٰةَ" to "3:3", "ٱلرِّبَوٰاْ" to "2:275", "ٱلنَّبِيِّۧنَ" to "2:177", "ٱلۡحَيَوٰةَ" to "2:86").forEach { (word, ayah) ->
            assertTrue("$word should be in $ayah", ayah in find(word))
        }
    }

    @Test fun aMatchIsHighlightedToTheEndOfAWordThatEndsInAnAlef() {
        val verse = surahs[1].jsonObject.getValue("verses").jsonArray[200].jsonPrimitive.content
        val range = ArabicText.findMatch(verse, "الدنيا")
        assertNotNull(range)
        val shown = verse.substring(range!!.first, range.last + 1)
        assertTrue("starts at the silent alef: $shown", shown.startsWith("ٱ"))
        assertTrue("ends on the final alef: $shown", shown.endsWith("ا"))
        assertEquals(1, shown.count { it == 'ٱ' })
    }

    @Test fun aMatchIsHighlightedInTheOriginalText() {
        val verse = surahs[0].jsonObject.getValue("verses").jsonArray[1].jsonPrimitive.content
        val range = ArabicText.findMatch(verse, "العالمين")
        assertNotNull(range)
        assertEquals("ٱلۡعَٰلَمِينَ", verse.substring(range!!.first, range.last + 1))
        assertNull(ArabicText.findMatch(verse, "الصلاة"))
    }
}
