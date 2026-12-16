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
     * Range of [text] matching [query] once both are normalized, or null. The range covers the
     * original characters, including diacritics that trail the last matched letter.
     */
    fun findMatch(text: String, query: String): IntRange? {
        val normalizedQuery = normalize(query).trim()
        if (normalizedQuery.isEmpty()) return null
        val folded = StringBuilder(text.length)
        val sourceIndex = IntArray(text.length)
        text.forEachIndexed { i, c ->
            if (!isMark(c)) {
                sourceIndex[folded.length] = i
                folded.append(fold(c))
            }
        }
        val idx = folded.indexOf(normalizedQuery)
        if (idx < 0) return null
        val start = sourceIndex[idx]
        var end = sourceIndex[idx + normalizedQuery.length - 1] + 1
        while (end < text.length && isMark(text[end])) end++
        return start until end
    }

    fun containsArabic(text: String): Boolean = text.any { it in '؀'..'ۿ' }

    private fun isMark(c: Char): Boolean =
        c in 'ؐ'..'ؚ' || c in 'ً'..'ٟ' || c == 'ٰ' ||
            c in 'ۖ'..'ۭ' || c == 'ـ'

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
    fun grouped(number: Int, locale: Locale): String =
        localize(java.text.NumberFormat.getIntegerInstance(Locale.ENGLISH).format(number), locale)
}
