package com.azayn.standby.power

import kotlin.math.abs

/** Android reports "screen off" shortly after our screen has already gone away. */
private const val JUST_HIDDEN_MILLIS = 3_000L

/** False when the screen went off because someone switched Standby itself off. Times are in milliseconds. */
fun shouldOpen(visible: Boolean, hiddenAt: Long?, now: Long): Boolean =
    !visible && (hiddenAt == null || now - hiddenAt > JUST_HIDDEN_MILLIS)

/** Whether gravity (m/s²) along the phone's short side [x] clearly beats its long side [y]. */
fun isSideways(x: Float, y: Float): Boolean = abs(x) > 4f && abs(x) > abs(y) * 1.5f
