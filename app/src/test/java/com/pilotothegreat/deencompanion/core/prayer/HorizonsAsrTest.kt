// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.prayer

import com.batoulapps.adhan2.CalculationMethod as AdhanMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.abs
import kotlin.time.ExperimentalTime

/**
 * Asr against the sun itself (standard and Hanafi, to 2099, both hemispheres). The minutes below are when the Sun's centre (geometric, no
 * refraction) reaches the Asr altitude, taken from NASA/JPL Horizons (DE441 ephemeris, topocentric,
 * 1-minute altitude series, the noon shadow read from the day's own highest altitude), as minutes
 * after 00:00 UT of the date. Asr is the moment the shadow equals the object plus its noon shadow.
 *
 * The library the engine uses reads the Sun's declination once, at the start of the UT day. In the
 * north that puts Asr one to five minutes out depending on the date; the engine now solves for the
 * Sun at Asr itself and stays within the minute everywhere. The old library's error is printed.
 */
@OptIn(ExperimentalTime::class)
class HorizonsAsrTest {

    private data class Case(val place: String, val lat: Double, val lon: Double, val date: String, val utMinutes: Double, val shadows: Int = 1)

    private val cases = listOf(
        Case("Oslo", 59.9139, 10.7522, "2026-03-20", 871.04),
        Case("Oslo", 59.9139, 10.7522, "2026-09-23", 854.44),
        Case("Reykjavik", 64.1466, -21.9426, "2026-03-20", 994.15),
        Case("Reykjavik", 64.1466, -21.9426, "2026-11-15", 852.17),
        Case("Reykjavik", 64.1466, -21.9426, "2026-01-15", 858.28),
        Case("Anchorage", 61.2181, -149.9003, "2026-09-23", 1493.73),
        Case("London", 51.5074, -0.1278, "2026-03-20", 925.73),
        Case("Muscat", 23.5880, 58.3829, "2026-03-20", 699.72),
        Case("Muscat", 23.5880, 58.3829, "2026-12-21", 664.88),
        Case("Dubai", 25.2048, 55.2708, "2026-03-20", 712.73),
        Case("Nairobi", -1.2921, 36.8219, "2026-06-21", 779.61),
        // Hanafi (shadow twice the object), the far future and the far south.
        Case("Reykjavik", 64.1466, -21.9426, "2026-01-15", 873.15, shadows = 2),
        Case("Oslo", 59.9139, 10.7522, "2099-03-20", 871.49),
        Case("Oslo", 59.9139, 10.7522, "2099-12-21", 727.45),
        Case("Ushuaia", -54.8019, -68.3029, "2026-06-21", 1077.71),
        Case("Ushuaia", -54.8019, -68.3029, "2026-12-21", 1337.25, shadows = 2),
        Case("Wellington", -41.2866, 174.7762, "2060-06-21", 161.06),
    )

    @Test fun asrIsWithinAMinuteOfTheSunEverywhere() {
        val report = StringBuilder("place | date | JPL truth (UT) | engine error (min) | old library error (min)\n")
        val bad = mutableListOf<String>()
        for (c in cases) {
            val date = LocalDate.parse(c.date)
            val truth = date.atStartOfDay(ZoneOffset.UTC).plusSeconds((c.utMinutes * 60).toLong())
            val engine = PrayerEngine.calculate(
                date, c.lat, c.lon, ZoneId.of("UTC"), CalculationMethod.MWL,
                if (c.shadows == 2) AsrSchool.HANAFI else AsrSchool.STANDARD, HighLatitudeMode.MIDDLE_OF_NIGHT, hijriMonth = 0,
            ).adhan.getValue(Prayer.ASR)
            val old = PrayerTimes(
                Coordinates(c.lat, c.lon), DateComponents(date.year, date.monthValue, date.dayOfMonth),
                AdhanMethod.MUSLIM_WORLD_LEAGUE.parameters.copy(madhab = if (c.shadows == 2) Madhab.HANAFI else Madhab.SHAFI),
            ).asr.let { java.time.Instant.ofEpochMilli(it.toEpochMilliseconds()).atZone(ZoneOffset.UTC) }
            val engineError = Duration.between(truth, engine).toSeconds() / 60.0
            val oldError = Duration.between(truth, old).toSeconds() / 60.0
            report.append("${c.place} | ${c.date} | ${"%.2f".format(c.utMinutes)} | ${"%+.2f".format(engineError)} | ${"%+.2f".format(oldError)}\n")
            if (abs(engineError) > 1.0) bad += "${c.place} ${c.date}: engine ${"%+.2f".format(engineError)} min"
        }
        File("build/reports").mkdirs()
        File("build/reports/horizons-asr.txt").writeText(report.toString())
        println(report)
        assertTrue("More than a minute from the Sun: $bad", bad.isEmpty())
    }
}
