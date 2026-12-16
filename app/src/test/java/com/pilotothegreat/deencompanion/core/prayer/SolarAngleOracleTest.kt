// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.prayer

import com.batoulapps.adhan2.CalculationMethod as AdhanMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.time.ExperimentalTime

/**
 * The engine's own evening solar-angle time (used for the Shia Maghrib) against Adhan's Isha for the
 * same angle, at latitudes where the angle is always reachable (|lat| <= 47), over 2026..2099.
 * Both round to the minute, so one minute is rounding and anything beyond is reported.
 */
@OptIn(ExperimentalTime::class)
class SolarAngleOracleTest {

    private class Case(val angle: Double, val lat: Double, val lon: Double, val date: LocalDate, val diff: Long, val note: String) {
        override fun toString() = "angle $angle lat ${"%.2f".format(Locale.ROOT, lat)} lon ${"%.2f".format(Locale.ROOT, lon)} $date diff $diff min $note"
    }

    private val angles = listOf(4.0, 4.5, 14.0, 17.0, 18.0)
    private val latitudes = (0 until 40).map { -45.0 + it * 92.0 / 39.0 }
    private val longitudes = listOf(
        174.76, -157.86, -175.2, -157.4, 58.38, -0.12, -21.9, 0.0, 90.0, -90.0, 120.0, -120.0, 30.0, 179.9, -179.9,
    )
    private val dates: List<LocalDate> = listOf(2026, 2040, 2055, 2070, 2085, 2099).flatMap { y ->
        listOf(2 to 10, 3 to 20, 6 to 21, 7 to 28, 9 to 22, 12 to 21).map { (m, d) -> LocalDate.of(y, m, d) }
    }

    private fun adhanIshaMinute(date: LocalDate, lat: Double, lon: Double, angle: Double): Pair<Long, Boolean> {
        val params = CalculationParameters(fajrAngle = 18.0, ishaAngle = angle, method = AdhanMethod.OTHER)
            .copy(highLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT)
        val c = Coordinates(lat, lon)
        val t = PrayerTimes(c, DateComponents(date.year, date.monthValue, date.dayOfMonth), params)
        val isha = t.isha.toEpochMilliseconds() / 60_000
        // Adhan caps Isha at sunset plus half the night; note when its answer sits on that cap.
        val next = date.plusDays(1)
        val tn = PrayerTimes(c, DateComponents(next.year, next.monthValue, next.dayOfMonth), params)
        val sunset = t.maghrib.toEpochMilliseconds() / 60_000.0
        val cap = sunset + (tn.sunrise.toEpochMilliseconds() / 60_000.0 - sunset) / 2.0
        return isha to (abs(isha - cap) <= 1.5)
    }

    @Test
    fun evening_angle_matches_adhan_isha() {
        val all = mutableListOf<Case>()
        val nulls = mutableListOf<Case>()
        val capped = mutableListOf<Case>()
        var compared = 0
        for (angle in angles) for (lat in latitudes) for (lon in longitudes) for (date in dates) {
            val (adhan, isCapped) = adhanIshaMinute(date, lat, lon, angle)
            val mine = SolarAngle.eveningTime(date, lat, lon, angle)
            if (mine == null) {
                nulls += Case(angle, lat, lon, date, 0, "SolarAngle null")
                continue
            }
            val diff = mine.toEpochSecond() / 60 - adhan
            val c = Case(angle, lat, lon, date, diff, if (isCapped) "adhan on its night cap" else "")
            if (isCapped) capped += c else {
                all += c
                compared++
            }
        }
        val abs = all.map { abs(it.diff).toDouble() }
        val signed = all.map { it.diff.toDouble() }
        val over1 = all.filter { abs(it.diff) > 1 }
        val sb = StringBuilder()
        sb.appendLine("SOLAR ANGLE ORACLE: SolarAngle.eveningTime vs adhan2 Isha, ${angles.size} angles x ${latitudes.size} lats x ${longitudes.size} lons x ${dates.size} dates")
        sb.appendLine("compared $compared, adhan on its night cap (skipped) ${capped.size}, SolarAngle null ${nulls.size}")
        sb.appendLine("|diff| minutes: max ${abs.max()}, mean ${"%.3f".format(Locale.ROOT, abs.average())}; signed mean (SolarAngle - adhan) ${"%.3f".format(Locale.ROOT, signed.average())}")
        sb.appendLine("histogram of diff: " + all.groupingBy { it.diff }.eachCount().toSortedMap().entries.joinToString(", ") { "${it.key}:${it.value}" })
        sb.appendLine("cases with |diff| > 1 min: ${over1.size}")
        sb.appendLine("by year, mean signed diff / mean |diff| / max |diff|:")
        all.groupBy { it.date.year }.toSortedMap().forEach { (y, l) ->
            sb.appendLine("  $y: ${"%.3f".format(Locale.ROOT, l.map { it.diff }.average())} / ${"%.3f".format(Locale.ROOT, l.map { abs(it.diff) }.average())} / ${l.maxOf { abs(it.diff) }}")
        }
        sb.appendLine("by angle, mean signed / max |diff|:")
        all.groupBy { it.angle }.toSortedMap().forEach { (a, l) ->
            sb.appendLine("  $a: ${"%.3f".format(Locale.ROOT, l.map { it.diff }.average())} / ${l.maxOf { abs(it.diff) }}")
        }
        sb.appendLine("by latitude band, max |diff|:")
        all.groupBy { Math.floor(it.lat / 15.0).toInt() * 15 }.toSortedMap().forEach { (b, l) ->
            sb.appendLine("  [$b,${b + 15}): ${l.maxOf { abs(it.diff) }}, >1 min: ${l.count { abs(it.diff) > 1 }}")
        }
        sb.appendLine("by longitude, max |diff|:")
        all.groupBy { it.lon }.toSortedMap().forEach { (lo, l) -> sb.appendLine("  $lo: ${l.maxOf { abs(it.diff) }}, >1 min: ${l.count { abs(it.diff) > 1 }}") }
        sb.appendLine("worst cases:")
        all.sortedByDescending { abs(it.diff) }.take(15).forEach { sb.appendLine("  $it") }
        sb.appendLine("SolarAngle null where adhan has an Isha (first 15 of ${nulls.size}):")
        nulls.take(15).forEach { sb.appendLine("  $it") }
        sb.appendLine("cases where adhan sat on its night cap (first 10 of ${capped.size}):")
        capped.take(10).forEach { sb.appendLine("  $it") }

        println(sb)
        val out = File("build/reports/solar-angle-oracle.txt")
        out.parentFile.mkdirs()
        out.writeText(sb.toString())

        assertEquals("SolarAngle returned null where adhan has an Isha", 0, nulls.size)
        assertTrue("SolarAngle differs from adhan's Isha by more than 1 minute in ${over1.size} cases, see build/reports/solar-angle-oracle.txt", over1.isEmpty())
    }
}
