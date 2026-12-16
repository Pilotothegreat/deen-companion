// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.prayer

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.abs

/**
 * The engine against an independent implementation, one place per method, on the solstices and
 * equinoxes and out to 2060: src/test/resources/aladhan-reference.csv, fetched from the Aladhan public
 * API (api.aladhan.com) with the same method, school and high-latitude rule.
 *
 * It is a cross-check, not an authority: both sides come from the same published formulas. What it
 * catches is the wrong preset behind a method name, a drifting year, a wrong zone or hemisphere,
 * and a rounding rule that moves every time by a minute. A difference over [LIMIT] minutes fails.
 */
class ReferenceTimesTest {

    private companion object {
        const val LIMIT = 2
        val METHODS = mapOf(
            0 to CalculationMethod.JAFARI, 1 to CalculationMethod.KARACHI, 2 to CalculationMethod.ISNA,
            3 to CalculationMethod.MWL, 4 to CalculationMethod.MAKKAH, 5 to CalculationMethod.EGYPT,
            7 to CalculationMethod.TEHRAN, 9 to CalculationMethod.KUWAIT, 10 to CalculationMethod.QATAR,
            11 to CalculationMethod.SINGAPORE, 13 to CalculationMethod.TURKEY, 16 to CalculationMethod.DUBAI,
        )
    }

    /**
     * Differences that are understood, each with the reason, so that nothing else can hide behind them.
     * The limit is not raised for them.
     */
    private fun knownDifference(method: CalculationMethod, prayer: Prayer, latitude: Double, diff: Int): String? = when {
        // adhan2's Dubai preset carries -3 min on sunrise and +3 on Asr (and Dhuhr, Maghrib); Aladhan's
        // Dubai method does not. Which matches Dubai's own timetable is unchecked; see the audit doc.
        method == CalculationMethod.DUBAI && (prayer == Prayer.SUNRISE || prayer == Prayer.ASR) && abs(diff) <= 4 ->
            "Dubai preset tuning differs"
        // Above ~45 degrees the reference's Asr is 3 minutes either side of the sun, the sign turning with
        // the season, like the library's own. NASA/JPL Horizons (HorizonsAsrTest) sides with the engine.
        prayer == Prayer.ASR && abs(latitude) > 45 && abs(diff) <= 4 -> "reference Asr reads the sun at the start of the day (JPL sides with the engine)"
        else -> null
    }

    @Test fun theEngineAgreesWithTheReferenceEverywhereAndEveryYear() {
        val rows = File("src/test/resources/aladhan-reference.csv").readLines().drop(1).map { it.split(",") }
        val report = StringBuilder("place | date | method | prayer | engine | reference | diff(min)\n")
        val bad = mutableListOf<String>()
        val known_ = mutableListOf<String>()
        var worst = 0
        for (r in rows) {
            val (place, lat, lon, zone, am, school, adj, date) = r
            val method = METHODS.getValue(am.toInt())
            val d = LocalDate.parse(date)
            val high = when (adj) { "1" -> HighLatitudeMode.MIDDLE_OF_NIGHT; "2" -> HighLatitudeMode.SEVENTH_OF_NIGHT; else -> HighLatitudeMode.MIDDLE_OF_NIGHT }
            val times = PrayerEngine.calculate(
                d, lat.toDouble(), lon.toDouble(), ZoneId.of(zone), method,
                if (school == "1") AsrSchool.HANAFI else AsrSchool.STANDARD, high, hijriMonth = 0,
            )
            val reference = listOf(Prayer.FAJR to r[8], Prayer.SUNRISE to r[9], Prayer.DHUHR to r[10], Prayer.ASR to r[11], Prayer.MAGHRIB to r[12], Prayer.ISHA to r[13])
            for ((prayer, text) in reference) {
                val mine = times.adhan.getValue(prayer)
                val theirs = d.atTime(LocalTime.parse(text)).atZone(ZoneId.of(zone))
                var diff = java.time.Duration.between(theirs, mine).toMinutes().toInt()
                // Isha after midnight is the next civil date on our side and the same date on theirs.
                if (abs(diff) > 600) diff = (diff + if (diff > 0) -1440 else 1440)
                report.append("$place | $date | $method | $prayer | ${mine.toLocalTime()} | $text | $diff\n")
                if (abs(diff) > worst) worst = abs(diff)
                val known = knownDifference(method, prayer, lat.toDouble(), diff)
                if (known != null && abs(diff) > LIMIT) { known_.add("$place $date $prayer ${"%+d".format(diff)} min: $known"); continue }
                if (abs(diff) > LIMIT) bad += "$place $date $method $prayer: engine ${mine.toLocalTime()} vs $text ($diff min)"
            }
        }
        File("build/reports").mkdirs()
        File("build/reports/reference-times.txt").writeText(report.toString())
        File("build/reports/reference-known-differences.txt").writeText(known_.joinToString("\n"))
        println("worst difference: $worst min over ${rows.size * 6} times, ${known_.size} known differences")
        assertTrue("Over $LIMIT minutes from the reference (worst $worst):\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}

private operator fun <T> List<T>.component6() = this[5]
private operator fun <T> List<T>.component7() = this[6]
private operator fun <T> List<T>.component8() = this[7]
