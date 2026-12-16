// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.calendar

import com.pilotothegreat.deencompanion.core.prayer.AsrSchool
import com.pilotothegreat.deencompanion.core.prayer.CalculationMethod
import com.pilotothegreat.deencompanion.core.prayer.DaySchedule
import com.pilotothegreat.deencompanion.core.prayer.Prayer
import com.pilotothegreat.deencompanion.core.prayer.PrayerConfig
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class HijriClockTest {
    private val muscat = PrayerConfig(23.5880, 58.3829, ZoneId.of("Asia/Muscat"), CalculationMethod.OMAN, AsrSchool.STANDARD)

    /** 1 Ramadan 1447 is 18 February 2026 by the Umm al-Qura table the app uses. */
    private val eveBefore = LocalDate.of(2026, 2, 17)

    @Test fun theDateOnScreenTurnsAtMaghribLikeTheCardsDo() {
        val maghrib = DaySchedule.forDate(eveBefore, muscat).adhan.getValue(Prayer.MAGHRIB)
        fun day(at: java.time.ZonedDateTime, flip: Boolean) = HijriClock.dateNow(at, muscat, 0, flip)!!.let { HijriCalendar.month(it) to HijriCalendar.day(it) }

        assertEquals("before sunset it is still 29 Sha'ban", 8 to 29, day(maghrib.minusMinutes(1), true))
        assertEquals("at sunset the first night of Ramadan has begun", 9 to 1, day(maghrib, true))
        assertEquals("with the flip off the civil date holds all evening", 8 to 29, day(maghrib.plusHours(3), false))
        assertEquals("and turns at midnight", 9 to 1, day(maghrib.plusHours(6), false))
    }

    @Test fun whereThePrayerTimesCannotBeWorkedOutTheDateStillComes() {
        // Murmansk in the first days of June has no twilight Isha for the library; the date must not depend on it.
        val murmansk = PrayerConfig(68.9707, 33.0749, ZoneId.of("Europe/Moscow"), CalculationMethod.MWL, AsrSchool.STANDARD)
        val at = LocalDate.of(2026, 1, 1).atTime(20, 0).atZone(murmansk.zone)
        assertEquals(true, HijriClock.dateNow(at, murmansk, 0, true) != null)
    }
}
