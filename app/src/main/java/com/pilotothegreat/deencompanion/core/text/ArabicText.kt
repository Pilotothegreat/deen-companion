// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.text

import java.text.DecimalFormatSymbols
import java.util.Locale

/** Search-oriented text folding for Arabic (diacritics, letter variants) and Latin (case). */
object ArabicText {

    fun normalize(text: String): String = buildString(text.length) {
        for (c in text) if (!isMark(c)) append(fold(c))
    }

    /**
     * A search-only skeleton of [text], on both sides of a search so the Uthmani mushaf and the way people
     * type meet. Never shown, never stored in place of the text.
     *
     * Beyond [normalize] it drops the letters the two spellings disagree about: every alef and hamza (the
     * Uthmani text writes a dagger alef where the ordinary spelling has an alef, and ء where it has آ),
     * the waw that seats the long a of الصلاة, الزكاة and الحياة, the alef maqsura that does the same in
     * التوراة and أدراك, and it reads the small high yeh as the ي it stands for (إبراهيم, النبيين).
     */
    fun searchKey(text: String): String = skeleton(text).first

    /**
     * Range of [text] matching [query] once both are reduced to their [searchKey], or null. The range
     * covers the original characters, including diacritics that trail the last matched letter.
     */
    fun findMatch(text: String, query: String): IntRange? {
        val key = searchKey(query)
        if (key.isEmpty()) return null
        val (folded, sourceIndex) = skeleton(text)
        val idx = folded.indexOf(key)
        if (idx < 0) return null
        var start = sourceIndex[idx]
        // The silent alef that opens ٱلۡعَٰلَمِينَ is part of the word the reader sees highlighted.
        while (start > 0 && isDroppedLetter(text[start - 1])) start--
        var end = sourceIndex[idx + key.length - 1] + 1
        // A final alef is not in the key but is part of the word: ٱلدُّنۡيَا is highlighted to its last letter.
        while (end < text.length && (isMark(text[end]) || isDroppedLetter(text[end]))) end++
        return start until end
    }

    /**
     * [text] with the spellings that only its marks reveal put into the ordinary letters: the small high
     * yeh becomes ي and the waw or alef maqsura standing for an alef goes. The skeleton does the same
     * as it reads the mushaf, and a query copied from the mushaf has to meet it first, because the
     * marks that decide these are gone once [normalize] has run.
     */
    fun ordinarySpelling(text: String): String = buildString(text.length) {
        text.forEachIndexed { i, c ->
            when {
                c == SMALL_HIGH_YEH -> append('ي')
                (c == 'و' || c == 'ى') && isLongAReplacement(text, i) -> Unit
                else -> append(c)
            }
        }
    }

    /** The skeleton of [text] with, for each of its characters, where it came from in [text]. */
    private fun skeleton(text: String): Pair<String, IntArray> {
        val out = StringBuilder(text.length)
        val source = IntArray(text.length)
        var wordStart = 0
        text.forEachIndexed { i, c ->
            val kept: Char = when {
                c == SMALL_HIGH_YEH -> 'ي'
                isMark(c) || isDroppedLetter(c) -> return@forEachIndexed
                c.isWhitespace() || c == NBSP -> {
                    // One space between words, none at either end. The mushaf writes the call "يا" joined to
                    // the word after it (يَٰٓأَيُّهَا), so a lone ي is not set apart from what follows.
                    val loneYa = out.length - wordStart == 1 && out.last() == 'ي'
                    if (out.isNotEmpty() && out.last() != ' ' && !loneYa) {
                        source[out.length] = i
                        out.append(' ')
                        wordStart = out.length
                    }
                    return@forEachIndexed
                }
                (c == 'و' || c == 'ى') && isLongAReplacement(text, i) -> return@forEachIndexed
                else -> fold(c)
            }
            source[out.length] = i
            out.append(kept)
        }
        while (out.isNotEmpty() && out.last() == ' ') out.setLength(out.length - 1)
        return out.toString() to source
    }

    /**
     * True for the waw or alef maqsura the Uthmani text writes in place of an alef: a waw before the
     * ta marbuta (صلوة) or before a dagger alef and a closing alef (ربوا), and an alef maqsura with a
     * dagger alef over it in the middle of a word (توريٰة for التوراة).
     */
    private fun isLongAReplacement(text: String, at: Int): Boolean {
        var j = at + 1
        var dagger = false
        while (j < text.length && isMark(text[j])) {
            if (text[j] == DAGGER_ALEF) dagger = true
            j++
        }
        val next = text.getOrNull(j) ?: return false
        return when (text[at]) {
            'و' -> next == 'ة' || (dagger && next in ALEFS)
            else -> dagger && next.isLetter()
        }
    }

    fun containsArabic(text: String): Boolean = text.any { it in '؀'..'ۿ' }

    private fun isMark(c: Char): Boolean =
        c in 'ؐ'..'ؚ' || c in 'ً'..'ٟ' || c == DAGGER_ALEF ||
            c in 'ۖ'..'ۭ' || c == 'ـ'

    /** Alefs and hamzas, which the skeleton leaves out. */
    private fun isDroppedLetter(c: Char): Boolean = c in ALEFS || c == 'ء' || c == 'ئ' || c == 'ؤ'

    private val ALEFS = "اأإآٱ"
    private const val DAGGER_ALEF = 'ٰ'
    private const val SMALL_HIGH_YEH = 'ۧ'
    private const val NBSP = '\u00A0'

    private fun fold(c: Char): Char = when (c) {
        'أ', 'إ', 'آ', 'ٱ' -> 'ا'
        'ة' -> 'ه'
        'ى' -> 'ي'
        else -> c.lowercaseChar()
    }
}

object Numerals {
    fun toArabicIndic(text: String): String = buildString(text.length) {
        for (c in text) append(if (c in '0'..'9') '٠' + (c - '0') else c)
    }

    /**
     * Arabic-Indic and Extended Arabic-Indic digits written as 0-9.
     *
     * Someone searching in Arabic types ٢:٢٥٥, and a reference is a number before it is a word.
     */
    fun toAscii(text: String): String = buildString(text.length) {
        for (c in text) append(
            when (c) {
                in '٠'..'٩' -> '0' + (c - '٠')
                in '۰'..'۹' -> '0' + (c - '۰')
                else -> c
            },
        )
    }

    /** Uses the locale's own digits (e.g. Arabic-Indic for ar-OM), as the platform formats times. */
    fun localize(text: String, locale: Locale): String {
        val zero = DecimalFormatSymbols.getInstance(locale).zeroDigit
        if (zero == '0') return text
        return buildString(text.length) {
            for (c in text) append(if (c in '0'..'9') zero + (c - '0') else c)
        }
    }

    fun format(number: Int, locale: Locale): String = localize(number.toString(), locale)

    /** For distances and counts that reach four digits: 1,901 km reads faster than 1901 km. */
    fun grouped(number: Int, locale: Locale): String = java.text.NumberFormat.getIntegerInstance(locale).format(number)
}
