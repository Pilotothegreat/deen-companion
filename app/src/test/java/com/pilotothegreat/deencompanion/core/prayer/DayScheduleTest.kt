// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.chrono.HijrahDate

class DayScheduleTest {
    private val date = LocalDate.of(2026, 9, 11)
    private val config = PrayerConfig(
        latitude = 23.5880,
        longitude = 58.3829,
        zone = ZoneId.of("Asia/Muscat"),
        method = CalculationMethod.MWL,
        asrSchool = AsrSchool.STANDARD,
        iqama = mapOf(
            Prayer.FAJR to IqamaRule.Offset(25),
            Prayer.DHUHR to IqamaRule.Fixed(LocalTime.of(12, 50)),
            Prayer.ASR to IqamaRule.Offset(20),
            Prayer.MAGHRIB to IqamaRule.Offset(10),
            Prayer.ISHA to IqamaRule.Fixed(LocalTime.of(18, 0)),
        ),
    )
    private val schedule = DaySchedule.forDate(date, config)

    @Test fun timesAreInOrder() {
        val times = Prayer.entries.map { schedule.adhan.getValue(it) }
        assertTrue(times.zipWithNext().all { (a, b) -> a.isBefore(b) })
    }

    @Test fun offsetIqama() =
        assertEquals(schedule.adhan.getValue(Prayer.FAJR).plusMinutes(25), schedule.iqama[Prayer.FAJR])

    @Test fun fixedIqama() = assertEquals(LocalTime.of(12, 50), schedule.iqama.getValue(Prayer.DHUHR).toLocalTime())

    @Test fun fixedIqamaNeverPrecedesAdhan() =
        assertEquals(schedule.adhan[Prayer.ISHA], schedule.iqama[Prayer.ISHA])

    @Test fun sunriseHasNoIqama() = assertTrue(Prayer.SUNRISE !in schedule.iqama)

    @Test fun nextSkipsSunrise() {
        val next = DaySchedule.next(schedule.adhan.getValue(Prayer.FAJR).plusMinutes(1), config)
        assertEquals(Prayer.DHUHR, next.prayer)
    }

    @Test fun nextAfterIshaIsTomorrowsFajr() {
        val next = DaySchedule.next(schedule.adhan.getValue(Prayer.ISHA).plusMinutes(1), config)
        assertEquals(Prayer.FAJR, next.prayer)
        assertEquals(date.plusDays(1), next.adhan.toLocalDate())
        assertEquals(next.adhan.plusMinutes(25), next.iqama)
    }

    @Test fun keysAreBackwardCompatible() {
        assertEquals("Fajr", Prayer.FAJR.key)
        assertEquals(Prayer.MAGHRIB, Prayer.fromKey("Maghrib"))
    }

    /**
     * The Makkah method's longer Ramadan Isha follows the Hijri date the reader sees. With the date
     * moved a day earlier, the last day of Sha'ban already reads as 1 Ramadan, so its Isha is later.
     */
    @Test fun ramadanIshaFollowsTheHijriAdjustment() {
        val firstOfRamadan = LocalDate.from(HijrahDate.of(1448, 9, 1))
        val eve = firstOfRamadan.minusDays(1)
        val makkah = config.copy(method = CalculationMethod.MAKKAH, iqama = emptyMap())
        val plain = DaySchedule.forDate(eve, makkah).adhan.getValue(Prayer.ISHA)
        val adjusted = DaySchedule.forDate(eve, makkah.copy(hijriAdjustment = 1)).adhan.getValue(Prayer.ISHA)
        assertEquals(plain.plusMinutes(30), adjusted)
    }

    @Test fun ishaAfterMidnightIsStillNextUntilItArrives() {
        // Oslo at midsummer: Isha of the 21st falls at about 00:12 on the 22nd. At 00:05 it is still ahead,
        // and the widgets and the tile must not skip it for the 22nd's Fajr.
        val oslo = PrayerConfig(
            latitude = 59.9139, longitude = 10.7522, zone = ZoneId.of("Europe/Oslo"),
            method = CalculationMethod.MWL, asrSchool = AsrSchool.STANDARD,
            highLatitude = HighLatitudeMode.TWILIGHT_ANGLE,
        )
        val night = java.time.ZonedDateTime.of(2026, 6, 22, 0, 5, 0, 0, oslo.zone)
        val next = DaySchedule.next(night, oslo)
        assertEquals(Prayer.ISHA, next.prayer)
        assertTrue(next.adhan.isAfter(night))
    }

    @Test fun anAlarmPastMidnightBelongsToTheDayItsAdhanWasOn() {
        val oslo = PrayerConfig(
            latitude = 59.9139, longitude = 10.7522, zone = ZoneId.of("Europe/Oslo"),
            method = CalculationMethod.MWL, asrSchool = AsrSchool.STANDARD,
            highLatitude = HighLatitudeMode.TWILIGHT_ANGLE,
        )
        val isha = DaySchedule.forDate(LocalDate.of(2026, 6, 21), oslo).adhan.getValue(Prayer.ISHA)
        assertEquals(LocalDate.of(2026, 6, 22), isha.toLocalDate())
        // The alarm for that adhan fires on the 22nd; it must still find the 21st's schedule.
        val found = DaySchedule.forAlarm(isha, Prayer.ISHA, oslo)
        assertEquals(LocalDate.of(2026, 6, 21), found.date)
        // And its iqama, a quarter of an hour later, the same.
        assertEquals(LocalDate.of(2026, 6, 21), DaySchedule.forAlarm(isha.plusMinutes(15), Prayer.ISHA, oslo).date)
        // An ordinary prayer still resolves to its own day.
        val fajr = DaySchedule.forDate(LocalDate.of(2026, 6, 22), oslo).adhan.getValue(Prayer.FAJR)
        assertEquals(LocalDate.of(2026, 6, 22), DaySchedule.forAlarm(fajr, Prayer.FAJR, oslo).date)
    }

    private val oslo = ZoneId.of("Europe/Oslo")

    @Test fun aFixedIqamaPastMidnightFollowsAnAdhanBeforeMidnight() {
        // Isha at 23:50, iqama fixed at 00:05: that is 15 minutes later, on the next civil day, not
        // 23 hours and 45 minutes earlier (which used to be clamped back to the adhan).
        val adhan = java.time.ZonedDateTime.of(2026, 6, 21, 23, 50, 0, 0, oslo)
        val iqama = DaySchedule.iqamaTime(adhan, IqamaRule.Fixed(LocalTime.of(0, 5)))
        assertEquals(adhan.plusMinutes(15), iqama)
        assertEquals(LocalDate.of(2026, 6, 22), iqama.toLocalDate())
    }

    @Test fun aFixedIqamaForAnEveningTimeDoesNotLandADayAfterAnAfterMidnightAdhan() {
        // Isha at 00:12 on the 22nd with an iqama fixed at 23:30: the 23:30 before it is earlier, so it
        // is moved to the adhan. It used to become 23:30 on the 22nd, nearly a day later.
        val adhan = java.time.ZonedDateTime.of(2026, 6, 22, 0, 12, 0, 0, oslo)
        assertEquals(adhan, DaySchedule.iqamaTime(adhan, IqamaRule.Fixed(LocalTime.of(23, 30))))
    }

    @Test fun aFixedIqamaAfterAnAfterMidnightAdhanIsUnchanged() {
        val adhan = java.time.ZonedDateTime.of(2026, 6, 22, 0, 12, 0, 0, oslo)
        assertEquals(adhan.plusMinutes(20), DaySchedule.iqamaTime(adhan, IqamaRule.Fixed(LocalTime.of(0, 32))))
    }

    @Test fun aFixedIqamaJustBeforeTheAdhanStillMovesToTheAdhan() {
        val adhan = java.time.ZonedDateTime.of(2026, 6, 22, 5, 10, 0, 0, oslo)
        assertEquals(adhan, DaySchedule.iqamaTime(adhan, IqamaRule.Fixed(LocalTime.of(5, 0))))
    }

    @Test fun aPrayedTapAfterMidnightBelongsToTheDayOfThePrayer() {
        // "Prayed" for Isha at 00:30 on the 22nd is for the 21st's Isha (00:12 on the 22nd), not the 22nd.
        val config = PrayerConfig(
            latitude = 59.9139, longitude = 10.7522, zone = oslo,
            method = CalculationMethod.MWL, asrSchool = AsrSchool.STANDARD,
            highLatitude = HighLatitudeMode.TWILIGHT_ANGLE,
        )
        val tap = java.time.ZonedDateTime.of(2026, 6, 22, 0, 30, 0, 0, oslo)
        assertEquals(LocalDate.of(2026, 6, 21), DaySchedule.forAlarm(tap, Prayer.ISHA, config).date)
        assertEquals(LocalDate.of(2026, 6, 22), tap.toLocalDate())
    }
}
