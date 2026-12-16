// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.text

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class NumeralsTest {

    @Test
    fun groupedUsesTheLocalesOwnSeparator() {
        assertEquals("1,901", Numerals.grouped(1901, Locale.ENGLISH))
        assertEquals("999", Numerals.grouped(999, Locale.ENGLISH))
        assertEquals("12,345", Numerals.grouped(12345, Locale.ENGLISH))
    }

    @Test
    fun groupedKeepsDigitsAndSeparatorFromTheSameSystem() {
        // A locale that writes Arabic-Indic digits must not get an ASCII comma between them,
        // which reads as a decimal mark; one that writes Latin digits must not get Arabic ones.
        val indic = Locale.forLanguageTag("ar-EG-u-nu-arab")
        val latin = Locale.forLanguageTag("ar-OM-u-nu-latn")
        val a = Numerals.grouped(1901, indic)
        assertEquals("١٩٠١".length + 1, a.length)
        assertEquals(true, a.none { it in '0'..'9' })
        assertEquals(false, a.contains(','))
        val l = Numerals.grouped(1901, latin)
        assertEquals(true, l.none { it in '٠'..'٩' })
    }

    @Test
    fun formatFollowsTheLocalesDigits() {
        assertEquals("1901", Numerals.format(1901, Locale.ENGLISH))
        assertEquals("١٩٠١", Numerals.format(1901, Locale.forLanguageTag("ar-EG-u-nu-arab")))
    }
}
