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
     * What a verse is searched by: two search-only keys, and a hit on either is a hit. Never shown, never
     * stored in place of the text.
     *
     * The Uthmani text spells some words differently from the way people type them, and no single key
     * serves both. The first key reads the text as it is written, as [normalize] does. The second reads
     * it as it is said: a dagger alef is an alef, the small high yeh is a ي, and the waw or alef maqsura
     * that only seats a dagger alef (صلوٰة, توريٰة) is not there, so الصلاة, الحياة and التوراة are found.
     *
     * Both keys leave every ordinary alef and hamza in, because dropping them made آمن the same search as
     * من. They only settle what the two spellings disagree about: ئ and ؤ are ء, a ء that only seats a
     * following alef inside a word (ءامن, القرءان) is not there, and the mushaf's call "يا" is joined to the
     * word it calls, as it is written.
     */
    fun indexKeys(text: String): Pair<String, String> =
        skeleton(text, Reading.AS_READ).first to skeleton(text, Reading.AS_WRITTEN).first

    /** What a query is looked for by: the letters typed, in the same folding, with no marks to read. */
    fun searchKey(text: String): String = skeleton(text, Reading.QUERY).first

    /**
     * Range of [text] matching [query], by either of its [indexKeys], or null. The range covers the
     * original characters, including diacritics that trail the last matched letter.
     */
    fun findMatch(text: String, query: String): IntRange? {
        val key = searchKey(query)
        if (key.isEmpty()) return null
        for (reading in listOf(Reading.AS_READ, Reading.AS_WRITTEN)) {
            val (folded, sourceIndex) = skeleton(text, reading)
            val idx = folded.indexOf(key)
            if (idx < 0) continue
            var start = sourceIndex[idx]
            // A hamza that only seated the alef after it is part of the word the reader sees highlighted.
            var before = start - 1
            while (before >= 0 && isMark(text[before])) before--
            if (before >= 0 && text[before] == 'ء' && folded.getOrNull(idx - 1) != 'ء') start = before
            var end = sourceIndex[idx + key.length - 1] + 1
            while (end < text.length && isMark(text[end])) end++
            return start until end
        }
        return null
    }

    /**
     * [text] with the spellings that only its marks reveal read into letters, for a query copied from the
     * mushaf: a ء that only seats an alef goes, and a hamza written on a tatweel becomes the letter it
     * stands for. It has to run before [normalize], because the marks that decide these are gone after.
     */
    fun ordinarySpelling(text: String): String = buildString(text.length) {
        text.forEachIndexed { i, c ->
            when {
                c == HAMZA_ABOVE || c == HAMZA_BELOW -> when (hamzaOnTatweel(text, i)) {
                    Seat.NONE -> append(c)
                    Seat.MADDA -> Unit
                    Seat.SEAT, Seat.HAMZA -> if (!seatsAlef(text, i)) append('ء')
                }
                c == 'ء' && seatsAlef(text, i) -> Unit
                else -> append(c)
            }
        }
    }

    private enum class Reading { AS_READ, AS_WRITTEN, QUERY }

    /** The key of [text] under [reading] with, for each of its characters, where it came from in [text]. */
    private fun skeleton(text: String, reading: Reading): Pair<String, IntArray> {
        val out = StringBuilder(text.length + 8)
        val source = IntArray(text.length + 8)
        var wordStart = 0
        val asRead = reading == Reading.AS_READ

        fun put(c: Char, at: Int) {
            source[out.length] = at
            out.append(c)
        }

        text.forEachIndexed { i, c ->
            when {
                c == HAMZA_ABOVE || c == HAMZA_BELOW ->
                    if (reading != Reading.QUERY) when (hamzaOnTatweel(text, i)) {
                        Seat.NONE, Seat.MADDA -> Unit
                        Seat.SEAT -> if (asRead) put('ا', i) else if (!seatsAlef(text, i)) put('ء', i)
                        Seat.HAMZA -> if (!seatsAlef(text, i)) put('ء', i)
                    }
                c == SMALL_HIGH_YEH -> if (asRead) put('ي', i)
                c == DAGGER_ALEF -> if (asRead) put('ا', i)
                isMark(c) -> Unit
                asRead && (c == 'و' || c == 'ى') && seatsDaggerAlef(text, i) -> Unit
                c == 'ئ' || c == 'ؤ' -> put('ء', i)
                c == 'ء' -> if (reading == Reading.QUERY || !seatsAlef(text, i)) put('ء', i)
                c.isWhitespace() || c == NBSP -> {
                    // One space between words, none at either end. The mushaf writes the call "يا" joined to
                    // the word after it (يَٰٓأَيُّهَا), so a word that is only that is not set apart.
                    val lone = out.length - wordStart == 2 && out[wordStart] == 'ي' && out[wordStart + 1] == 'ا'
                    if (out.isNotEmpty() && out.last() != ' ' && !lone) {
                        put(' ', i)
                        wordStart = out.length
                    } else if (lone) wordStart = out.length - 2
                }
                else -> put(fold(c), i)
            }
        }
        while (out.isNotEmpty() && out.last() == ' ') out.setLength(out.length - 1)
        return out.toString() to source
    }

    /** True for a ء inside a word that only seats the alef after it: ءامن, القرءان. A final alef keeps it (شيءا). */
    private fun seatsAlef(text: String, at: Int): Boolean {
        var j = at + 1
        while (j < text.length && isMark(text[j])) j++
        if (text.getOrNull(j) != 'ا') return false
        var k = j + 1
        while (k < text.length && isMark(text[k])) k++
        return text.getOrNull(k)?.isLetter() == true
    }

    /**
     * True for the waw or alef maqsura the Uthmani text writes only to seat a dagger alef, in place of an
     * alef: the waw of صلوٰة and ربوٰا, the ى of توريٰة. Without the dagger it is an ordinary letter.
     */
    private fun seatsDaggerAlef(text: String, at: Int): Boolean {
        var j = at + 1
        var dagger = false
        while (j < text.length && isMark(text[j])) {
            if (text[j] == DAGGER_ALEF) dagger = true
            j++
        }
        val next = text.getOrNull(j) ?: return false
        if (!dagger) return false
        return if (text[at] == 'و') next in ALEFS || next == 'ة' else next.isLetter()
    }

    private enum class Seat { NONE, MADDA, SEAT, HAMZA }

    /**
     * What a hamza mark standing on a tatweel is. After a fatha it is the madda of بآيات (before an alef),
     * or the seat of يسأل (otherwise); anywhere else on a tatweel it is a hamza (شيئا). Off a tatweel it is
     * an ordinary mark.
     */
    private fun hamzaOnTatweel(text: String, at: Int): Seat {
        var j = at - 1
        while (j >= 0 && text[j] in 'ً'..'ٓ') j--
        if (j < 0 || text[j] != 'ـ') return Seat.NONE
        if (text[at] == HAMZA_ABOVE && j == at - 1 && text.getOrNull(at + 1) == 'َ') {
            return if (text.getOrNull(at + 2) == 'ا') Seat.MADDA else Seat.SEAT
        }
        return Seat.HAMZA
    }

    fun containsArabic(text: String): Boolean = text.any { it in '؀'..'ۿ' }

    private fun isMark(c: Char): Boolean =
        c in 'ؐ'..'ؚ' || c in 'ً'..'ٟ' || c == DAGGER_ALEF ||
            c in 'ۖ'..'ۭ' || c == 'ـ'

    private val ALEFS = "اأإآٱ"
    private const val HAMZA_ABOVE = 'ٔ'
    private const val HAMZA_BELOW = 'ٕ'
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
