// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.prayer

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Invariant sweep over every bundled town, with no reference data: the six times must come in order,
 * Dhuhr must sit near the solar noon implied by the town's longitude and its zone's real offset, and
 * Dhuhr must not jump from one day to the next except across a DST change.
 *
 * Default run: years 2026, 2035, 2050, 2075, 2099, 28 dates a year, MWL and OMAN (about a minute).
 * Full run (`PRAYER_SWEEP_FULL=1` in the environment or system properties): every day 2026..2099.
 * The report goes to stdout and to `build/reports/prayer-sweep.txt`.
 */
class PrayerSweepTest {

    private class City(val name: String, val country: String, val lat: Double, val lon: Double, val zoneId: String) {
        val label get() = "$name ($country ${"%.2f".format(lat)},${"%.2f".format(lon)} $zoneId)"
    }

    private class Failure(val kind: String, val city: City, val detail: String)

    private val failures = ConcurrentLinkedQueue<Failure>()
    private val dhuhrJump = ConcurrentHashMap<City, Double>()
    private val dhuhrJumpWhere = ConcurrentHashMap<City, String>()
    private val ishaNextDay = java.util.concurrent.atomic.AtomicLong()
    private val calcs = java.util.concurrent.atomic.AtomicLong()

    private val POLAR_DECISION_LATITUDE = 66.0

    private fun full() = System.getenv("PRAYER_SWEEP_FULL") == "1" || System.getProperty("PRAYER_SWEEP_FULL") == "1"

    private fun loadCities(): List<City> {
        val root = Json.parseToJsonElement(File("src/main/assets/cities.json").readText()).jsonObject
        return root.getValue("cities").jsonArray.map { row ->
            val r: JsonArray = row.jsonArray
            City(
                r[0].jsonPrimitive.content, r[2].jsonPrimitive.content,
                r[3].jsonPrimitive.double, r[4].jsonPrimitive.double, r[5].jsonPrimitive.content,
            )
        }
    }

    private fun sampleDates(year: Int): List<LocalDate> {
        if (full()) return generateSequence(LocalDate.of(year, 1, 1)) { it.plusDays(1) }.takeWhile { it.year == year }.toList()
        val dates = mutableListOf<LocalDate>()
        for (m in 1..12) {
            dates += LocalDate.of(year, m, 1)
            dates += LocalDate.of(year, m, 15)
        }
        dates += LocalDate.of(year, 3, 20)
        dates += LocalDate.of(year, 6, 21)
        dates += LocalDate.of(year, 9, 22)
        dates += LocalDate.of(year, 12, 21)
        return dates
    }

    /** Equation of time in minutes (Spencer-style fit, good to about 30 s). */
    private fun equationOfTimeMinutes(date: LocalDate): Double {
        val b = 2 * PI * (date.dayOfYear - 81) / 365.0
        return 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b)
    }

    private fun circularMinutes(a: Double, b: Double): Double {
        val d = ((a - b) % 1440.0 + 1440.0) % 1440.0
        return if (d > 720) 1440 - d else d
    }

    private fun minuteOfDay(t: ZonedDateTime) = t.hour * 60.0 + t.minute

    private fun dstNear(zone: ZoneId, date: LocalDate): Boolean {
        val from = date.minusDays(1).atStartOfDay(zone).toInstant()
        val to = date.plusDays(2).atStartOfDay(zone).toInstant()
        val next = zone.rules.nextTransition(from) ?: return false
        return next.instant < to
    }

    private fun fail(kind: String, city: City, detail: String) {
        failures += Failure(kind, city, detail)
    }

    private fun checkDay(city: City, zone: ZoneId, date: LocalDate, method: CalculationMethod, checkJump: Boolean) {
        val day = try {
            calcs.incrementAndGet()
            PrayerEngine.calculate(date, city.lat, city.lon, zone, method, AsrSchool.STANDARD, HighLatitudeMode.AUTO)
        } catch (t: Throwable) {
            val top = t.stackTrace.take(3).joinToString(" < ") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
            fail("EXCEPTION", city, "$date $method ${t::class.simpleName}: ${t.message} at $top")
            return
        }
        val t = Prayer.entries.map { day.adhan.getValue(it) }
        for (i in 0 until 5) {
            if (!t[i].isBefore(t[i + 1])) {
                fail(if (i == 4) "ORDER_MAGHRIB_ISHA" else "ORDER", city, "$date $method ${Prayer.entries[i]} ${t[i].toLocalTime()} !< ${Prayer.entries[i + 1]} ${t[i + 1].toLocalTime()}")
            }
        }
        if (t[5].toLocalDate() != date) ishaNextDay.incrementAndGet()
        if (Duration.between(t[4], t[5]).toHours() > 12) {
            fail("ISHA_TOO_FAR", city, "$date $method Maghrib ${t[4].toLocalTime()} Isha ${t[5]}")
        }

        // Zone and longitude plausibility (warning only).
        val dhuhr = t[2]
        val expected = 720.0 - city.lon * 4.0 + dhuhr.offset.totalSeconds / 60.0 - equationOfTimeMinutes(date)
        val off = circularMinutes(minuteOfDay(dhuhr), expected)
        if (off >= 40.0) {
            fail("PLAUSIBILITY", city, "$date $method dhuhr ${dhuhr.toLocalTime()} vs expected ${"%.0f".format(expected)} min, off ${"%.0f".format(off)} min, offset ${dhuhr.offset}")
        }
        if (dhuhr.toLocalDate() != date) {
            fail("DHUHR_OTHER_DATE", city, "$date $method dhuhr $dhuhr")
        }

        if (checkJump && !dstNear(zone, date)) {
            val next = try {
                PrayerEngine.calculate(date.plusDays(1), city.lat, city.lon, zone, method, AsrSchool.STANDARD, HighLatitudeMode.AUTO)
            } catch (_: Throwable) {
                return
            }
            // Twilight changes slowly from night to night except where the cap takes over at high latitude;
            // a jump of more than two hours below 55 degrees is the library having lost the sun.
            fun gaps(d: DayTimes) = Duration.between(d.adhan.getValue(Prayer.MAGHRIB), d.adhan.getValue(Prayer.ISHA)).toMinutes() to
                Duration.between(d.adhan.getValue(Prayer.FAJR), d.adhan.getValue(Prayer.SUNRISE)).toMinutes()
            val (i0, f0) = gaps(day)
            val (i1, f1) = gaps(next)
            if (abs(city.lat) < 55 && (abs(i1 - i0) > 120 || abs(f1 - f0) > 120)) {
                fail("TWILIGHT_JUMP", city, "$date $method Isha gap $i0 -> $i1 min, Fajr gap $f0 -> $f1 min")
            }
            val jump = circularMinutes(minuteOfDay(dhuhr), minuteOfDay(next.adhan.getValue(Prayer.DHUHR)))
            dhuhrJump.merge(city, jump) { a, b -> maxOf(a, b) }
            if (jump > (dhuhrJump[city] ?: 0.0) - 1e-9) dhuhrJumpWhere[city] = "$date +1d ${"%.0f".format(jump)} min"
        }
    }

    @Test
    fun everyTownKeepsTheInvariants() {
        val started = System.nanoTime()
        val cities = loadCities()
        val years = if (full()) (2026..2099).toList() else listOf(2026, 2035, 2050, 2075, 2099)
        val methods = if (full()) listOf(CalculationMethod.MWL) else listOf(CalculationMethod.MWL, CalculationMethod.OMAN)
        val datesByYear = years.associateWith { sampleDates(it) }

        val zones = HashMap<String, ZoneId?>()
        val bad = ConcurrentLinkedQueue<Failure>()
        cities.forEach { c ->
            val z = zones.getOrPut(c.zoneId) { runCatching { ZoneId.of(c.zoneId) }.getOrNull() }
            if (z == null) bad += Failure("ZONE_UNRESOLVED", c, c.zoneId)
            if (abs(c.lat) > 90.0 || abs(c.lon) > 180.0 || c.lat.isNaN() || c.lon.isNaN()) bad += Failure("COORD_RANGE", c, "${c.lat},${c.lon}")
        }
        failures.addAll(bad)

        // Zone against longitude (warning only): a zone whose standard time is more than 3.5 h away
        // from the town's mean solar time is probably the wrong zone or the wrong coordinates.
        cities.forEach { c ->
            val z = zones[c.zoneId] ?: return@forEach
            val std = z.rules.getStandardOffset(java.time.Instant.parse("2026-01-01T00:00:00Z")).totalSeconds / 3600.0
            val gap = c.lon / 15.0 - std
            if (abs(gap) > 3.5) failures += Failure("ZONE_LONGITUDE", c, "standard offset ${"%.1f".format(std)} h vs longitude ${"%.1f".format(c.lon / 15.0)} h, gap ${"%.1f".format(gap)} h")
        }

        cities.parallelStream().forEach { city ->
            val zone = zones[city.zoneId] ?: return@forEach
            for (year in years) {
                for (date in datesByYear.getValue(year)) {
                    for (m in methods) checkDay(city, zone, date, m, checkJump = m == CalculationMethod.MWL && (!full() || date.dayOfMonth == 15))
                }
            }
        }

        // Dense pass: every day of three years for the towns where twilight angles get marginal.
        val denseYears = if (full()) emptyList() else listOf(2026, 2062, 2099)
        val northern = cities.filter { abs(it.lat) >= 45.0 }
        northern.parallelStream().forEach { city ->
            val zone = zones[city.zoneId] ?: return@forEach
            for (year in denseYears) {
                var d = LocalDate.of(year, 1, 1)
                while (d.year == year) {
                    for (m in methods) checkDay(city, zone, d, m, checkJump = false)
                    d = d.plusDays(1)
                }
            }
        }

        // Dhuhr day-to-day jumps above 4 minutes, outside DST changes.
        dhuhrJump.entries.filter { it.value > 4.0 }.forEach { (c, v) ->
            fail("DHUHR_JUMP", c, "max ${"%.0f".format(v)} min, at ${dhuhrJumpWhere[c]}")
        }

        val seconds = (System.nanoTime() - started) / 1e9
        val report = buildReport(cities.size, years, methods, seconds)
        println(report)
        val out = File("build/reports/prayer-sweep.txt")
        out.parentFile.mkdirs()
        out.writeText(report)

        val engineKinds = setOf("EXCEPTION", "ORDER", "ORDER_MAGHRIB_ISHA", "ISHA_TOO_FAR", "TWILIGHT_JUMP", "ZONE_UNRESOLVED", "COORD_RANGE", "DHUHR_JUMP")
        // Above the polar circle's edge the library throws or returns an Asr after Maghrib, and what to
        // show there (the nearest latitude, a fixed-latitude rule, or nothing) is a decision for the
        // owner, not a calculation: see docs/audits/2.5-logic.md. The report still lists every case.
        val polar = failures.filter { it.kind in engineKinds && abs(it.city.lat) >= POLAR_DECISION_LATITUDE }
        println("pending the polar decision, not asserted: ${polar.size} cases in ${polar.map { it.city }.distinct().size} towns")
        val hard = failures.filter { it.kind in engineKinds && abs(it.city.lat) < POLAR_DECISION_LATITUDE }
        assertTrue(
            "${hard.size} hard invariant failures, see build/reports/prayer-sweep.txt: " +
                hard.groupBy { it.kind }.mapValues { it.value.size },
            hard.isEmpty(),
        )
    }

    /**
     * Where the twilight angle is only just reachable (latitude 48 to 62 in summer) Adhan can return
     * an Isha or Fajr that is hours off on the one or two days where the sun's lowest point crosses
     * the angle. This scans latitudes in 0.1 degree steps over every day of 2026 and 2062 and counts the
     * days where the six times are out of order or the engine throws. It prints and writes a report,
     * and asserts nothing.
     */
    @Test
    fun marginalTwilightDaysAreCounted() {
        val zone = ZoneId.of("UTC")
        val sb = StringBuilder("MARGINAL TWILIGHT DAYS: lat 48.0..62.0 step 0.1 (141 lats), lon 0, mode AUTO, every day of 2026 and 2062 (730 days)\n")
        val methods = listOf(CalculationMethod.MWL, CalculationMethod.OMAN, CalculationMethod.ISNA, CalculationMethod.EGYPT, CalculationMethod.KARACHI, CalculationMethod.TURKEY)
        for (m in methods) {
            val examples = ConcurrentLinkedQueue<String>()
            val bad = java.util.concurrent.atomic.AtomicInteger()
            (0..140).toList().parallelStream().forEach { k ->
                val lat = 48.0 + k * 0.1
                for (y in listOf(2026, 2062)) {
                    var d = LocalDate.of(y, 1, 1)
                    while (d.year == y) {
                        val why = try {
                            val t = PrayerEngine.calculate(d, lat, 0.0, zone, m).adhan
                            val l = Prayer.entries.map { t.getValue(it) }
                            val i = (0 until 5).firstOrNull { !l[it].isBefore(l[it + 1]) }
                            if (i == null) null else "${Prayer.entries[i]} ${l[i].toLocalTime()} !< ${Prayer.entries[i + 1]} ${l[i + 1].toLocalTime()}"
                        } catch (t: Throwable) {
                            t::class.simpleName
                        }
                        if (why != null) {
                            bad.incrementAndGet()
                            examples += "lat ${"%.1f".format(lat)} $d $why"
                        }
                        d = d.plusDays(1)
                    }
                }
            }
            sb.appendLine("$m: ${bad.get()} bad days of ${141 * 730}")
            examples.sorted().take(6).forEach { sb.appendLine("    $it") }
        }
        println(sb)
        val out = File("build/reports/prayer-marginal-twilight.txt")
        out.parentFile.mkdirs()
        out.writeText(sb.toString())
    }

    private fun buildReport(cityCount: Int, years: List<Int>, methods: List<CalculationMethod>, seconds: Double): String {
        val sb = StringBuilder()
        sb.appendLine("PRAYER SWEEP ${if (full()) "FULL" else "thinned"}: $cityCount towns, years ${years.first()}..${years.last()} (${years.size}), methods $methods")
        sb.appendLine("dense pass: ${if (full()) 0 else 3} years x every day for towns with |lat| >= 45\nengine calls: ${calcs.get()}, Isha on the next civil date: ${ishaNextDay.get()}, wall time ${"%.1f".format(seconds)} s")
        val byKind = failures.groupBy { it.kind }
        if (byKind.isEmpty()) sb.appendLine("no failures of any kind")
        for ((kind, unsorted) in byKind.toSortedMap()) {
            val list = unsorted.sortedWith(compareBy({ it.city.name }, { it.city.lat }, { it.detail }))
            val towns = list.map { it.city }.toSet()
            val countries = list.groupBy { it.city.country }.mapValues { e -> e.value.map { it.city }.toSet().size }
            sb.appendLine()
            sb.appendLine("== $kind: ${list.size} cases, ${towns.size} towns, ${countries.size} countries ==")
            sb.appendLine("|lat| range ${"%.1f".format(towns.minOf { abs(it.lat) })}..${"%.1f".format(towns.maxOf { abs(it.lat) })}, distinct dates ${list.mapNotNull { Regex("""^\d{4}-\d{2}-\d{2}""").find(it.detail)?.value }.toSet().size}")
            sb.appendLine("worst towns (cases): " + list.groupingBy { it.city }.eachCount().entries.sortedByDescending { it.value }.take(8).joinToString("; ") { "${it.key.name} ${it.key.country}=${it.value}" })
            sb.appendLine("countries (towns): " + countries.entries.sortedByDescending { it.value }.take(25).joinToString(", ") { "${it.key}=${it.value}" })
            val months = list.mapNotNull { Regex("""^(\d{4})-(\d{2})-""").find(it.detail)?.groupValues?.get(2) }.groupingBy { it }.eachCount().toSortedMap()
            if (months.isNotEmpty()) sb.appendLine("by month: " + months.entries.joinToString(", ") { "${it.key}=${it.value}" })
            sb.appendLine("towns: " + towns.take(40).joinToString("; ") { "${it.name} ${it.country} ${"%.1f".format(it.lat)}" })
            list.distinctBy { it.city }.take(10).forEach { sb.appendLine("  ${it.city.label}: ${it.detail}") }
        }
        val jumps = dhuhrJump.values.sorted()
        if (jumps.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Dhuhr day-to-day change outside DST: towns ${jumps.size}, max ${"%.1f".format(jumps.last())} min, p99.9 ${"%.1f".format(jumps[(jumps.size * 0.999).toInt().coerceAtMost(jumps.size - 1)])} min, >4 min: ${jumps.count { it > 4.0 }}")
        }
        return sb.toString()
    }
}
