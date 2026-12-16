// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/**
 * The calendar over the years: every day answers, months are 29 or 30 days, and each year has
 * one Ramadan, one Eid al-Fitr, one Arafah and one Eid al-Adha. The key dates are printed to
 * build/reports so they can be set beside the published Umm al-Qura table.
 */
class HijriYearsTest {

    private val from = LocalDate.of(2024, 1, 1)
    private val to = LocalDate.of(2100, 12, 31)

    private fun days() = generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }

    @Test fun everyDayToTheEndOfThisCenturyHasADate() {
        val missing = days().filter { HijriCalendar.date(it) == null }.toList()
        assertTrue("no Hijri date for ${missing.take(3)} (${missing.size} days)", missing.isEmpty())
    }

    @Test fun monthsAreTwentyNineOrThirtyDaysAndNeverSkipADay() {
        var previous = HijriCalendar.date(from)!!
        var run = 1
        for (day in days().drop(1)) {
            val today = HijriCalendar.date(day)!!
            val d = HijriCalendar.day(today)
            val pd = HijriCalendar.day(previous)
            if (d == pd + 1) {
                run++
            } else {
                assertEquals("a month starts on day 1 at $day", 1, d)
                assertTrue("month ended after $pd days at $day", pd in 29..30)
                run = 1
            }
            previous = today
        }
    }

    @Test fun eachYearHasOneOfEachKeyDayAndTheyAreInTheRightOrder() {
        val lines = StringBuilder("year  1 Ramadan   1 Shawwal   9 Dhul Hijjah   10 Dhul Hijjah   1 Muharram   10 Muharram   (Gregorian)\n")
        val byYear = days().groupBy { HijriCalendar.year(HijriCalendar.date(it)!!) }
        for ((year, dates) in byYear.toSortedMap()) {
            if (dates.size < 340) continue // the first and last Hijri years are partial
            fun on(month: Int, day: Int) = dates.filter {
                val h = HijriCalendar.date(it)!!
                HijriCalendar.month(h) == month && HijriCalendar.day(h) == day
            }
            val ramadan = on(9, 1); val fitr = on(10, 1); val arafah = on(12, 9); val adha = on(12, 10)
            val muharram = on(1, 1); val ashura = on(1, 10)
            listOf(ramadan, fitr, arafah, adha, muharram, ashura).forEach { assertEquals("year $year", 1, it.size) }
            assertTrue("Ramadan comes before Eid al-Fitr in $year", ramadan[0].isBefore(fitr[0]))
            val ramadanDays = dates.count { HijriCalendar.month(HijriCalendar.date(it)!!) == 9 }
            assertTrue("Ramadan $year has $ramadanDays days", ramadanDays in 29..30)
            lines.append("$year  ${ramadan[0]}  ${fitr[0]}  ${arafah[0]}  ${adha[0]}  ${muharram[0]}  ${ashura[0]}\n")
        }
        File("build/reports").mkdirs()
        File("build/reports/hijri-key-dates.txt").writeText(lines.toString())
        println(lines)
    }

    @Test fun theTableEndsWhereTheFrameworkSaysItDoes() {
        // Beyond the table HijriCalendar.date answers null and every caller must cope. Find the edge.
        var last = to
        while (HijriCalendar.date(last.plusYears(1)) != null && last.year < 2400) last = last.plusYears(1)
        println("Umm al-Qura table answers until at least $last")
        assertNotNull(HijriCalendar.date(LocalDate.of(2100, 6, 1)))
    }
}
