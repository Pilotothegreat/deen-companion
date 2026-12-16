// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.astro

import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * The sun's daily events, found by reading the sun at the moment of each event.
 *
 * The solar position is the NOAA form of Meeus, *Astronomical Algorithms*, chapter 25 (public
 * equations; accurate to a few seconds from 1900 to 2100). Each event is found by iterating on
 * the sun's declination and the equation of time AT THE EVENT. That matters for Asr: the library
 * the engine builds on reads the declination once, at the start of the day, and so puts Asr up to
 * five minutes out in the north, where the shadow changes fastest and the declination moves most
 * (see docs/audits/2.5-logic.md). Times are minutes after 00:00 UT of the civil date.
 */
object SolarEvents {

    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)

    private class Sun(val declination: Double, val equationOfTime: Double)

    private fun julianDay(date: LocalDate): Double {
        var y = date.year; var m = date.monthValue
        if (m <= 2) { y -= 1; m += 12 }
        val a = y / 100
        val b = 2 - a + a / 4
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + date.dayOfMonth + b - 1524.5
    }

    private fun sunAt(jd: Double): Sun {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = (280.46646 + t * (36000.76983 + t * 0.0003032)) % 360
        val m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
        val c = sin(rad(m)) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(rad(2 * m)) * (0.019993 - 0.000101 * t) + sin(rad(3 * m)) * 0.000289
        val trueLong = l0 + c
        val omega = 125.04 - 1934.136 * t
        val lambda = trueLong - 0.00569 - 0.00478 * sin(rad(omega))
        val eps0 = 23.0 + (26.0 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val eps = eps0 + 0.00256 * cos(rad(omega))
        val decl = deg(asin(sin(rad(eps)) * sin(rad(lambda))))
        val y = tan(rad(eps / 2)).let { it * it }
        val eot = 4.0 * deg(
            y * sin(2 * rad(l0)) - 2 * e * sin(rad(m)) + 4 * e * y * sin(rad(m)) * cos(2 * rad(l0)) -
                0.5 * y * y * sin(4 * rad(l0)) - 1.25 * e * e * sin(2 * rad(m)),
        )
        return Sun(decl, eot)
    }

    /** Minutes after 00:00 UT of [date] at which the sun crosses the meridian. */
    fun noon(date: LocalDate, longitude: Double): Double {
        var minutes = 720.0 - 4.0 * longitude
        repeat(4) { minutes = 720.0 - 4.0 * longitude - sunAt(julianDay(date) + minutes / 1440.0).equationOfTime }
        return minutes
    }

    /** The time the sun reaches [altitude] degrees, before or after noon; null if it never does. */
    fun atAltitude(date: LocalDate, latitude: Double, longitude: Double, altitude: Double, afterNoon: Boolean): Double? {
        var minutes = noon(date, longitude)
        repeat(6) {
            val sun = sunAt(julianDay(date) + minutes / 1440.0)
            val cosH = (sin(rad(altitude)) - sin(rad(latitude)) * sin(rad(sun.declination))) /
                (cos(rad(latitude)) * cos(rad(sun.declination)))
            if (cosH < -1.0 || cosH > 1.0) return null
            val h = deg(acos(cosH)) * 4.0
            val transit = 720.0 - 4.0 * longitude - sun.equationOfTime
            minutes = if (afterNoon) transit + h else transit - h
        }
        return minutes
    }

    fun sunrise(d: LocalDate, lat: Double, lon: Double) = atAltitude(d, lat, lon, -0.833, false)
    fun sunset(d: LocalDate, lat: Double, lon: Double) = atAltitude(d, lat, lon, -0.833, true)

    /** Asr: the shadow equals [shadowFactor] (1 standard, 2 Hanafi) times the object plus its noon shadow. */
    fun asr(date: LocalDate, latitude: Double, longitude: Double, shadowFactor: Int): Double? {
        var minutes = noon(date, longitude) + 240.0
        repeat(8) {
            val sun = sunAt(julianDay(date) + minutes / 1440.0)
            val altitude = deg(atan(1.0 / (shadowFactor + tan(rad(abs(latitude - sun.declination))))))
            minutes = atAltitude(date, latitude, longitude, altitude, true) ?: return null
        }
        return minutes
    }

    /** Fajr or Isha at a sun depression of [angle] degrees. */
    fun twilight(date: LocalDate, lat: Double, lon: Double, angle: Double, evening: Boolean) =
        atAltitude(date, lat, lon, -angle, evening)
}
