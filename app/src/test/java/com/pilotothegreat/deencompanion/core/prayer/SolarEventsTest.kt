// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.prayer

import com.pilotothegreat.deencompanion.core.astro.SolarEvents
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.abs

/**
 * The solver (SolarEvents) against the library the engine builds on, for sunrise, solar noon and
 * sunset, over every place in the reference file, the solstices, equinoxes and the middle of each
 * month, in 2026, 2045, 2070 and 2099: a trend with the year would be drift. Asr is not an
 * independent check any more, since the engine now uses the solver for it; HorizonsAsrTest holds it
 * to NASA/JPL's ephemeris instead. The library's noon is one minute late for the Muslim World League,
 * which is that method's own adjustment, not an error.
 */
class SolarEventsTest {

    private data class Place(val name: String, val lat: Double, val lon: Double, val zone: String)

    private fun places() = File("src/test/resources/aladhan-reference.csv").readLines().drop(1)
        .map { it.split(",") }.map { Place(it[0], it[1].toDouble(), it[2].toDouble(), it[3]) }.distinctBy { it.name }

    private fun dates(): List<LocalDate> = listOf(2026, 2045, 2070, 2099).flatMap { y ->
        (1..12).map { LocalDate.of(y, it, 15) } + listOf(LocalDate.of(y, 3, 20), LocalDate.of(y, 6, 21), LocalDate.of(y, 9, 23), LocalDate.of(y, 12, 21))
    }

    /** Minutes after 00:00 UT of the civil date, as the oracle counts them. */
    private fun minutesUt(time: java.time.ZonedDateTime, date: LocalDate): Double =
        java.time.Duration.between(date.atStartOfDay(ZoneOffset.UTC), time).toSeconds() / 60.0

    @Test fun sunriseNoonSunsetAndAsrFollowTheSunAtTheEvent() {
        class Stat { var worst = 0.0; var where = "" ; var sum = 0.0; var n = 0 }
        val stats = linkedMapOf<String, Stat>()
        val worstByPlace = linkedMapOf<String, Double>()
        val byYear = sortedMapOf<String, MutableList<Double>>()
        for (p in places()) for (d in dates()) {
            val zone = ZoneId.of(p.zone)
            for (school in AsrSchool.entries) {
                val t = PrayerEngine.calculate(d, p.lat, p.lon, zone, CalculationMethod.MWL, school, HighLatitudeMode.MIDDLE_OF_NIGHT, hijriMonth = 0)
                val checks = mapOf(
                    "sunrise" to (t.adhan.getValue(Prayer.SUNRISE) to SolarEvents.sunrise(d, p.lat, p.lon)),
                    "noon" to (t.adhan.getValue(Prayer.DHUHR) to SolarEvents.noon(d, p.lon)),
                    "sunset" to (t.adhan.getValue(Prayer.MAGHRIB) to SolarEvents.sunset(d, p.lat, p.lon)),
                    "asr-${school.name.lowercase()}" to (t.adhan.getValue(Prayer.ASR) to SolarEvents.asr(d, p.lat, p.lon, if (school == AsrSchool.HANAFI) 2 else 1)),
                )
                for ((name, pair) in checks) {
                    val (engine, oracle) = pair
                    if (oracle == null) continue
                    // The engine's civil date can differ from UT's by a day; fold to the nearest.
                    var diff = minutesUt(engine, d) - oracle
                    while (diff > 720) diff -= 1440; while (diff < -720) diff += 1440
                    // The engine rounds to the minute, so up to 0.5 min of rounding is not error.
                    val stat = stats.getOrPut(name) { Stat() }
                    stat.n++; stat.sum += diff
                    if (abs(diff) > abs(stat.worst)) { stat.worst = diff; stat.where = "${p.name} $d" }
                    worstByPlace.merge("${p.name}/$name", abs(diff), ::maxOf)
                    byYear.getOrPut("$name ${d.year}") { mutableListOf() }.add(diff)
                }
            }
        }
        val shape = StringBuilder("\nAsr (standard) signed error, engine - oracle, mean/worst minutes:\n")
        val asrRows = mutableListOf<Triple<Place, LocalDate, Double>>()
        for (p in places()) for (d in dates()) {
            val t = PrayerEngine.calculate(d, p.lat, p.lon, ZoneId.of(p.zone), CalculationMethod.MWL, AsrSchool.STANDARD, HighLatitudeMode.MIDDLE_OF_NIGHT, hijriMonth = 0)
            val o = SolarEvents.asr(d, p.lat, p.lon, 1) ?: continue
            var diff = minutesUt(t.adhan.getValue(Prayer.ASR), d) - o
            while (diff > 720) diff -= 1440; while (diff < -720) diff += 1440
            asrRows += Triple(p, d, diff)
        }
        fun band(row: Triple<Place, LocalDate, Double>) = when { abs(row.first.lat) < 25 -> "0-25" ; abs(row.first.lat) < 40 -> "25-40"; abs(row.first.lat) < 52 -> "40-52"; else -> "52+" }
        shape.append("by latitude band:\n")
        asrRows.groupBy(::band).toSortedMap().forEach { (k, v) -> shape.append("  $k n=${v.size} mean=${"%.2f".format(v.map { it.third }.average())} worst=${"%.2f".format(v.maxOf { abs(it.third) })}\n") }
        shape.append("by year (all places):\n")
        asrRows.groupBy { it.second.year }.toSortedMap().forEach { (k, v) -> shape.append("  $k mean=${"%.2f".format(v.map { it.third }.average())} worst=${"%.2f".format(v.maxOf { abs(it.third) })}\n") }
        shape.append("by month, latitude 52+ only (north sign for Reykjavik/Oslo/Anchorage, 15th of month):\n")
        asrRows.filter { band(it) == "52+" && it.second.dayOfMonth == 15 }.groupBy { it.second.monthValue }.toSortedMap()
            .forEach { (k, v) -> shape.append("  month $k mean=${"%.2f".format(v.map { it.third }.average())} worst=${"%.2f".format(v.maxOf { abs(it.third) })}\n") }
        shape.append("by month, latitude 25-40 (15th):\n")
        asrRows.filter { band(it) == "25-40" && it.second.dayOfMonth == 15 }.groupBy { it.second.monthValue }.toSortedMap()
            .forEach { (k, v) -> shape.append("  month $k mean=${"%.2f".format(v.map { it.third }.average())} worst=${"%.2f".format(v.maxOf { abs(it.third) })}\n") }
        val out = StringBuilder("event | n | mean diff (min, engine - oracle) | worst | where\n")
        stats.forEach { (k, v) -> out.append("$k | ${v.n} | ${"%.2f".format(v.sum / v.n)} | ${"%.2f".format(v.worst)} | ${v.where}\n") }
        out.append("\nworst per place and event:\n")
        worstByPlace.entries.sortedByDescending { it.value }.take(25).forEach { out.append("${it.key}: ${"%.2f".format(it.value)}\n") }
        out.append("\nper year (signed mean / worst |diff|, minutes): a trend with the year would be drift\n")
        byYear.filterKeys { it.startsWith("sunrise") || it.startsWith("sunset") || it.startsWith("noon") }.forEach { (k, v) ->
            out.append("  $k  ${"%+.2f".format(v.average())} / ${"%.2f".format(v.maxOf { abs(it) })}\n")
        }
        out.append(shape)
        out.append("\nMWL method adjustments: ${CalculationMethod.MWL.parameters().methodAdjustments}\n")
        out.append("DUBAI method adjustments: ${CalculationMethod.DUBAI.parameters().methodAdjustments}\n")
        File("build/reports").mkdirs()
        File("build/reports/solar-events.txt").writeText(out.toString())
        println(out)
        val bad = stats.filter { (k, v) -> !k.startsWith("asr") && abs(v.worst) > 1.6 }
        assertTrue("sunrise, noon and sunset drift: $bad", bad.isEmpty())
    }
}
