package com.azayn.standby.standby

import java.time.LocalTime
import kotlin.math.sqrt

/** From [start] up to but not including [end], past midnight if [end] is earlier. */
fun isInSchedule(now: LocalTime, start: LocalTime, end: LocalTime): Boolean =
    if (start <= end) now >= start && now < end else now >= start || now < end

private const val DIMMEST = 0.01f
private const val BRIGHTEST = 0.30f

/** Squared, because the eye notices small steps far more when the screen is dim. */
fun sliderToBrightness(slider: Float): Float = DIMMEST + (BRIGHTEST - DIMMEST) * slider * slider

fun brightnessToSlider(brightness: Float): Float =
    sqrt(((brightness - DIMMEST) / (BRIGHTEST - DIMMEST)).coerceIn(0f, 1f))
