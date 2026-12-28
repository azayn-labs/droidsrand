package com.azayn.standby.clocks

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class HandAnglesTest {
    private fun check(time: LocalTime, hour: Float, minute: Float, second: Float) {
        val angles = handAngles(time)
        assertEquals(hour, angles.hour, 0.01f)
        assertEquals(minute, angles.minute, 0.01f)
        assertEquals(second, angles.second, 0.01f)
    }

    @Test fun midnight() = check(LocalTime.MIDNIGHT, 0f, 0f, 0f)
    @Test fun `reference picture time`() = check(LocalTime.of(10, 9, 30), 304.75f, 57f, 180f)
    @Test fun `afternoon uses the same dial`() = check(LocalTime.of(15, 0, 0), 90f, 0f, 0f)
}
