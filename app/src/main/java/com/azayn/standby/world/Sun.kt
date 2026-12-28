package com.azayn.standby.world

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Noon UTC on 1 January 2000, the usual zero point for sun formulas. */
private const val J2000_SECONDS = 946_728_000L

/** The point on Earth where the sun is directly overhead, in degrees. */
data class SunPosition(val latitude: Double, val longitude: Double)

/** The Astronomical Almanac's low-precision formula: good to a small fraction of a degree. */
fun sunPosition(at: Instant): SunPosition {
    val days = (at.epochSecond - J2000_SECONDS) / 86_400.0
    val meanLongitude = 280.460 + 0.9856474 * days
    val anomaly = Math.toRadians(357.528 + 0.9856003 * days)
    val ecliptic = Math.toRadians(meanLongitude + 1.915 * sin(anomaly) + 0.020 * sin(2 * anomaly))
    val tilt = Math.toRadians(23.439)
    val latitude = Math.toDegrees(asin(sin(tilt) * sin(ecliptic)))
    val rightAscension = Math.toDegrees(atan2(cos(tilt) * sin(ecliptic), cos(ecliptic)))
    val siderealDegrees = 280.46062 + 360.98564737 * days
    return SunPosition(latitude, (rightAscension - siderealDegrees + 180).mod(360.0) - 180)
}

fun isDaylight(latitude: Double, longitude: Double, sun: SunPosition): Boolean {
    val lat = Math.toRadians(latitude)
    val sunLat = Math.toRadians(sun.latitude)
    val hourAngle = Math.toRadians(longitude - sun.longitude)
    return sin(lat) * sin(sunLat) + cos(lat) * cos(sunLat) * cos(hourAngle) > 0
}

/** Latitude where day meets night at [longitude]. */
fun terminatorLatitude(longitude: Double, sun: SunPosition): Double {
    // At an equinox the line runs pole to pole; a hair of tilt keeps the formula defined.
    val tilt = if (abs(sun.latitude) < 0.01) 0.01 else sun.latitude
    return Math.toDegrees(atan(-cos(Math.toRadians(longitude - sun.longitude)) / tan(Math.toRadians(tilt))))
}

/** How a city's clock compares with the local one. */
data class CityOffset(val days: Int, val minutes: Int)

fun cityOffset(at: Instant, city: ZoneId, local: ZoneId): CityOffset {
    val there = at.atZone(city)
    val here = at.atZone(local)
    return CityOffset(
        days = ChronoUnit.DAYS.between(here.toLocalDate(), there.toLocalDate()).toInt(),
        minutes = (there.offset.totalSeconds - here.offset.totalSeconds) / 60,
    )
}

fun hoursLabel(minutes: Int): String {
    val sign = if (minutes < 0) "\u2212" else "+"
    val rest = abs(minutes) % 60
    return sign + abs(minutes) / 60 + if (rest == 0) "" else ":%02d".format(rest)
}
