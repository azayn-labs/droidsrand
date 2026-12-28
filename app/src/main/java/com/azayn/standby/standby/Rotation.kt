package com.azayn.standby.standby

import kotlin.math.abs

/** How far past a side the phone may lean before we stop trusting that side. */
private const val SNAP_TOLERANCE = 30

/**
 * Snaps a raw sensor angle to 0, 90 or 270. Keeps [current] when the phone is flat (-1),
 * upside down, or near a diagonal, so the picture doesn't flip back and forth.
 */
fun snapAngle(degrees: Int, current: Int): Int {
    if (degrees < 0) return current
    return listOf(0, 90, 270).firstOrNull { side ->
        val gap = abs(degrees - side) % 360
        minOf(gap, 360 - gap) <= SNAP_TOLERANCE
    } ?: current
}

/**
 * Clockwise degrees to turn our content so it looks upright.
 * The sensor counts the phone's clockwise turn; the display counts the opposite way.
 */
fun contentRotation(phoneAngle: Int, displayRotation: Int): Int =
    (360 - phoneAngle - displayRotation).mod(360)
