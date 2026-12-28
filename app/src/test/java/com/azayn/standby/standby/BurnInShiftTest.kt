package com.azayn.standby.standby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BurnInShiftTest {
    private val day = (0L until 1440L).map(::burnInShift)

    @Test fun `moves every minute, a little at a time`() = day.zipWithNext().forEach { (a, b) ->
        assertNotEquals(a, b)
        assertTrue(abs(a.x - b.x) <= 2 && abs(a.y - b.y) <= 2)
    }

    @Test fun `stays within the limit and is centred overall`() {
        assertTrue(day.all { abs(it.x) <= BURN_IN_LIMIT && abs(it.y) <= BURN_IN_LIMIT })
        assertEquals(0.0, day.map { it.x }.average(), 0.5)
        assertEquals(0.0, day.map { it.y }.average(), 0.5)
    }

    @Test fun `visits many positions`() = assertTrue(day.toSet().size >= 40)
}
