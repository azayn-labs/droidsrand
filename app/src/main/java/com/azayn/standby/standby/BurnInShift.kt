package com.azayn.standby.standby

import kotlin.math.abs

const val BURN_IN_LIMIT = 6

data class Shift(val x: Int, val y: Int)

/**
 * Offset in dp for a given minute. Each axis walks back and forth one step a minute; the
 * different lengths make the pair wander over the whole area instead of along one line.
 */
fun burnInShift(minute: Long): Shift =
    Shift(zigzag(minute, BURN_IN_LIMIT), zigzag(minute, BURN_IN_LIMIT - 1))

private fun zigzag(step: Long, limit: Int): Int {
    val period = 4L * limit
    val position = (step + limit).mod(period).toInt()
    return limit - abs(position - 2 * limit)
}
