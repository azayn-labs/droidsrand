package com.azayn.standby.clocks

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class ClockPartsTest {
    @Test fun `24 hour keeps the leading zero`() = assertEquals("09" to "41", clockParts(LocalTime.of(9, 41), true))
    @Test fun `12 hour drops it`() = assertEquals("9" to "05", clockParts(LocalTime.of(21, 5), false))
    @Test fun `midnight and noon are twelve`() {
        assertEquals("12", clockParts(LocalTime.MIDNIGHT, false).first)
        assertEquals("12", clockParts(LocalTime.NOON, false).first)
        assertEquals("00", clockParts(LocalTime.MIDNIGHT, true).first)
    }
}
