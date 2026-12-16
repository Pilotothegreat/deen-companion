// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.calendar

import com.pilotothegreat.deencompanion.core.prayer.DaySchedule
import com.pilotothegreat.deencompanion.core.prayer.Prayer
import com.pilotothegreat.deencompanion.core.prayer.PrayerConfig
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.chrono.HijrahDate

/**
 * The Islamic day begins at sunset, not at midnight. Every night-anchored occasion depends on it:
 * the odd nights of Ramadan, Laylat al-Qadr, the takbir of Eid, reading al-Kahf from Thursday
 * evening. Anchoring the Hijri date to the civil day instead puts all of them out by one.
 *
 * The flip is a setting because a mushaf date printed on a phone is also read as "today's date",
 * and some people would rather it matched the calendar on the wall.
 */
object HijriClock {

    /**
     * The Hijri date in force at [now]. After [maghrib] the next Islamic day has begun, so the date
     * is taken from tomorrow.
     */
    fun dateAt(now: ZonedDateTime, maghrib: ZonedDateTime?, adjustmentDays: Int, flipAtMaghrib: Boolean): HijrahDate? {
        val civil = if (flipAtMaghrib && maghrib != null && !now.isBefore(maghrib)) {
            now.toLocalDate().plusDays(1)
        } else {
            now.toLocalDate()
        }
        return HijriCalendar.date(civil, adjustmentDays)
    }

    /** The Hijri date in force now, for a screen that has only the settings: finds today's Maghrib itself. */
    fun dateNow(now: ZonedDateTime, config: PrayerConfig, adjustmentDays: Int, flipAtMaghrib: Boolean): HijrahDate? {
        // Far north in midsummer or midwinter the library can give no Maghrib at all. The date must not
        // depend on it: fall back to the civil date rather than let a header or a widget throw.
        val maghrib = if (flipAtMaghrib) {
            runCatching { DaySchedule.forDate(now.toLocalDate(), config).adhan[Prayer.MAGHRIB] }.getOrNull()
        } else null
        return dateAt(now, maghrib, adjustmentDays, flipAtMaghrib)
    }

    /** True once the Islamic day has turned over, which is what makes a card say "tonight". */
    fun isAfterMaghrib(now: ZonedDateTime, maghrib: ZonedDateTime?): Boolean =
        maghrib != null && !now.isBefore(maghrib)

    /** The civil date the Islamic day beginning at [nightOf]'s sunset belongs to. */
    fun civilDateOfNight(nightOf: LocalDate, afterMaghrib: Boolean): LocalDate =
        if (afterMaghrib) nightOf.plusDays(1) else nightOf
}
