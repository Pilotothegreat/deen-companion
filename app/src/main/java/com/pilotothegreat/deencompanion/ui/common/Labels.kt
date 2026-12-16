// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.ui.common

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.StringRes
import com.pilotothegreat.deencompanion.R
import com.pilotothegreat.deencompanion.core.prayer.AsrSchool
import com.pilotothegreat.deencompanion.core.prayer.CalculationMethod
import com.pilotothegreat.deencompanion.core.prayer.HighLatitudeMode
import com.pilotothegreat.deencompanion.core.prayer.Prayer
import com.pilotothegreat.deencompanion.core.tasbih.Dhikr
import com.pilotothegreat.deencompanion.core.text.Numerals
import com.pilotothegreat.deencompanion.core.calendar.HijriCalendar
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.util.Locale

@get:StringRes
val Prayer.nameRes: Int
    get() = when (this) {
        Prayer.FAJR -> R.string.fajr
        Prayer.SUNRISE -> R.string.sunrise
        Prayer.DHUHR -> R.string.dhuhr
        Prayer.ASR -> R.string.asr
        Prayer.MAGHRIB -> R.string.maghrib
        Prayer.ISHA -> R.string.isha
    }

@get:StringRes
val Dhikr.labelRes: Int
    get() = when (this) {
        Dhikr.SUBHAN_ALLAH -> R.string.tasbih_dhikr_subhanallah
        Dhikr.ALHAMDULILLAH -> R.string.tasbih_dhikr_alhamdulillah
        Dhikr.ALLAHU_AKBAR -> R.string.tasbih_dhikr_allahuakbar
        Dhikr.LA_ILAHA_ILLALLAH -> R.string.tasbih_dhikr_lailahaillallah
    }

@get:StringRes
val CalculationMethod.labelRes: Int
    get() = when (this) {
        CalculationMethod.OMAN -> R.string.calc_oman
        CalculationMethod.MWL -> R.string.calc_mwl
        CalculationMethod.ISNA -> R.string.calc_isna
        CalculationMethod.EGYPT -> R.string.calc_egypt
        CalculationMethod.MAKKAH -> R.string.calc_makkah
        CalculationMethod.KARACHI -> R.string.calc_karachi
        CalculationMethod.JAFARI -> R.string.calc_jafari
        CalculationMethod.TEHRAN -> R.string.calc_tehran
        CalculationMethod.DUBAI -> R.string.calc_dubai
        CalculationMethod.KUWAIT -> R.string.calc_kuwait
        CalculationMethod.QATAR -> R.string.calc_qatar
        CalculationMethod.SINGAPORE -> R.string.calc_singapore
        CalculationMethod.TURKEY -> R.string.calc_turkey
        CalculationMethod.MOONSIGHTING -> R.string.calc_moonsighting
    }

@get:StringRes
val HighLatitudeMode.labelRes: Int
    get() = when (this) {
        HighLatitudeMode.AUTO -> R.string.high_latitude_auto
        HighLatitudeMode.MIDDLE_OF_NIGHT -> R.string.high_latitude_middle
        HighLatitudeMode.SEVENTH_OF_NIGHT -> R.string.high_latitude_seventh
        HighLatitudeMode.TWILIGHT_ANGLE -> R.string.high_latitude_twilight
    }

@get:StringRes
val AsrSchool.labelRes: Int
    get() = when (this) {
        AsrSchool.STANDARD -> R.string.asr_standard
        AsrSchool.HANAFI -> R.string.asr_hanafi
    }

/** Locale-aware formatting shared by screens, widgets and notifications. */
object Formatters {

    /**
     * A formatter that writes its numbers in the locale's own digits.
     *
     * `ofPattern` alone gives Western digits even in an Arabic locale, so every caller had to
     * remember `withDecimalStyle` — and the four that did were four copies of the same line.
     */
    fun pattern(pattern: String, locale: Locale): DateTimeFormatter =
        patterns.getOrPut(pattern to locale) { DateTimeFormatter.ofPattern(pattern, locale).withDecimalStyle(DecimalStyle.of(locale)) }

    /** Formatters are immutable and costly to build; Today's countdown asked for a new one every second. */
    private val patterns = java.util.concurrent.ConcurrentHashMap<Pair<String, Locale>, DateTimeFormatter>()

    /** Clock time honoring the device's 12/24-hour preference and the locale's digits. */
    fun time(context: Context, time: LocalTime, locale: Locale): String =
        // A no-break space before AM or PM: "11:25 PM" must never be split across two lines.
        pattern(if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a", locale).format(time).replace(' ', '\u00A0')

    /** Countdown such as "2:05:09" or "5:09". */
    fun countdown(duration: Duration, locale: Locale): String {
        val total = duration.seconds.coerceAtLeast(0)
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        val text = if (h > 0) "%d:%02d:%02d".format(Locale.ROOT, h, m, s) else "%d:%02d".format(Locale.ROOT, m, s)
        return Numerals.localize(text, locale)
    }

    fun number(value: Int, locale: Locale): String = Numerals.format(value, locale)

    fun grouped(value: Int, locale: Locale): String = Numerals.grouped(value, locale)

    /** A date such as "14 Mar", for an expiry the reader needs to recognise at a glance. */
    fun date(epochMillis: Long, zone: java.time.ZoneId, locale: Locale): String =
        pattern("d MMM", locale).format(java.time.Instant.ofEpochMilli(epochMillis).atZone(zone))

    /** The Hijri date in the reader's own digits, for the widget's quiet state. */
    fun hijri(date: java.time.chrono.HijrahDate, locale: Locale): String =
        Numerals.localize(HijriCalendar.format(date, locale), locale)

    /** A byte count as whole megabytes, for cache sizes. */
    fun megabytes(bytes: Long): String = "${bytes / (1024 * 1024)} MB"

    /** Keeps [text] (e.g. "+3" or "UTC+04:00") in left-to-right order inside Arabic text. */
    fun ltr(text: String): String = "\u2066$text\u2069"
}
