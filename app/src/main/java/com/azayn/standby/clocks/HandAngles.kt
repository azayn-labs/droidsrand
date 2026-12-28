package com.azayn.standby.clocks

import java.time.LocalTime

/** Degrees clockwise from 12. */
data class HandAngles(val hour: Float, val minute: Float, val second: Float)

fun handAngles(time: LocalTime): HandAngles {
    val minutes = time.minute + time.second / 60f
    return HandAngles(
        hour = (time.hour % 12 + minutes / 60f) * 30f,
        minute = minutes * 6f,
        second = time.second * 6f,
    )
}
