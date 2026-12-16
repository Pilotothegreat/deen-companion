// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.moment

import com.pilotothegreat.deencompanion.core.calendar.HijriCalendar
import com.pilotothegreat.deencompanion.core.calendar.HijriClock
import com.pilotothegreat.deencompanion.core.calendar.Occasions
import com.pilotothegreat.deencompanion.core.prayer.AsrSchool
import com.pilotothegreat.deencompanion.core.prayer.CalculationMethod
import com.pilotothegreat.deencompanion.core.prayer.DaySchedule
import com.pilotothegreat.deencompanion.core.prayer.Prayer
import com.pilotothegreat.deencompanion.core.prayer.PrayerConfig
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Walks Ramadan and Dhul Hijjah, with the date turning at Maghrib and without, in half-hour steps, for several years and three very
 * different towns, and holds each card to a window worked out here from the civil dates and the
 * prayer times alone, without going through the card code's own date logic: the night of the Nth is
 * from the sunset that ends day N-1 to Fajr; Suhoor the two hours before Fajr of a fasting day;
 * iftar the hour before to half an hour after the Maghrib of a fasting day; the takbir from Fajr of
 * Arafah to Asr of the thirteenth.
 */
class OccasionsSweepTest {

    private class Town(val name: String, val config: PrayerConfig)

    private val towns = listOf(
        Town("Muscat", PrayerConfig(23.5880, 58.3829, ZoneId.of("Asia/Muscat"), CalculationMethod.OMAN, AsrSchool.STANDARD)),
        Town("London", PrayerConfig(51.5074, -0.1278, ZoneId.of("Europe/London"), CalculationMethod.MWL, AsrSchool.STANDARD)),
        Town("Sydney", PrayerConfig(-33.8688, 151.2093, ZoneId.of("Australia/Sydney"), CalculationMethod.MWL, AsrSchool.STANDARD)),
    )

    private fun civil(year: Int, month: Int, day: Int): LocalDate? {
        var d = LocalDate.of(2026, 1, 1)
        val end = LocalDate.of(2040, 12, 31)
        while (!d.isAfter(end)) {
            val h = HijriCalendar.date(d)!!
            if (HijriCalendar.year(h) == year && HijriCalendar.month(h) == month && HijriCalendar.day(h) == day) return d
            d = d.plusDays(1)
        }
        return null
    }

    private fun sched(t: Town, d: LocalDate) = DaySchedule.forDate(d, t.config)

    @Test fun everyCardIsInForceWhenItShouldBeAndNotOtherwise() {
        val problems = mutableListOf<String>()
        var checked = 0
        for (flip in listOf(true, false)) for (hy in 1447..1452) for (t in towns) {
            val r1 = civil(hy, 9, 1) ?: continue
            val ramadanDays = generateSequence(r1) { it.plusDays(1) }.takeWhile { HijriCalendar.month(HijriCalendar.date(it)!!) == 9 }.toList()
            val eve = r1.minusDays(1)
            val h9 = civil(hy, 12, 9)!!
            val h13 = civil(hy, 12, 13)!!

            // Expected windows, from the civil dates.
            val nights = mutableListOf<Pair<ZonedDateTime, ZonedDateTime>>()
            for (n in listOf(21, 23, 25, 27, 29)) {
                val dayN = ramadanDays.getOrNull(n - 1) ?: continue
                nights += sched(t, dayN.minusDays(1)).adhan.getValue(Prayer.MAGHRIB) to sched(t, dayN).adhan.getValue(Prayer.FAJR)
            }
            val suhoor = ramadanDays.map { sched(t, it).adhan.getValue(Prayer.FAJR).let { f -> f.minusHours(2) to f } }
            val iftar = ramadanDays.map { sched(t, it).adhan.getValue(Prayer.MAGHRIB).let { m -> m.minusHours(1) to m.plusMinutes(30) } }
            val takbir = sched(t, h9).adhan.getValue(Prayer.FAJR) to sched(t, h13).adhan.getValue(Prayer.ASR)

            fun expected(window: Pair<ZonedDateTime, ZonedDateTime>, at: ZonedDateTime) = !at.isBefore(window.first) && at.isBefore(window.second)

            val zone = t.config.zone
            val ranges = listOf(eve.minusDays(1) to ramadanDays.last().plusDays(2), h9.minusDays(3) to h13.plusDays(3))
            for ((from, to) in ranges) {
                var at = from.atStartOfDay(zone)
                val end = to.atStartOfDay(zone)
                while (at.isBefore(end)) {
                    val today = sched(t, at.toLocalDate()); val tomorrow = sched(t, at.toLocalDate().plusDays(1))
                    val hijri = HijriClock.dateAt(at, today.adhan[Prayer.MAGHRIB], 0, flip)!!
                    val got = Occasions.at(at, hijri, today, tomorrow, anchoredAtMaghrib = flip).map { it.id }.toSet()
                    fun check(id: String, want: Boolean) {
                        checked++
                        if ((id in got) != want) problems += "${t.name} $hy $id at $at (flip $flip): expected $want"
                    }
                    check("odd-night", nights.any { expected(it, at) })
                    check("suhoor", suhoor.any { expected(it, at) })
                    check("iftar", iftar.any { expected(it, at) })
                    check("takbir", expected(takbir, at))
                    at = at.plusMinutes(30)
                }
            }
        }
        val byCard = problems.groupBy { it.split(" ")[2] }
        val summary = byCard.map { (k, v) -> "$k: ${v.size} half-hours wrong, first: ${v.first()}" }.joinToString("\n")
        java.io.File("build/reports").mkdirs()
        java.io.File("build/reports/occasions-sweep.txt").writeText("checked $checked\n$summary\n")
        println("checked $checked half-hour cards; wrong: ${problems.size}\n$summary")
        assertTrue("$summary", problems.isEmpty())
    }
}
