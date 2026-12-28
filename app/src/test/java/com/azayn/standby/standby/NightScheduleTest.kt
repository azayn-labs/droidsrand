package com.azayn.standby.standby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class NightScheduleTest {
    private fun at(hour: Int, minute: Int = 0) = LocalTime.of(hour, minute)
    private fun night(now: LocalTime) = isInSchedule(now, at(22), at(7))

    @Test fun `runs past midnight`() {
        assertTrue(night(at(22))); assertTrue(night(at(23, 59))); assertTrue(night(at(0))); assertTrue(night(at(6, 59)))
        assertFalse(night(at(7))); assertFalse(night(at(12))); assertFalse(night(at(21, 59)))
    }

    @Test fun `also works within one day`() {
        assertTrue(isInSchedule(at(14), at(13), at(15)))
        assertFalse(isInSchedule(at(15), at(13), at(15)))
        assertFalse(isInSchedule(at(2), at(13), at(15)))
    }

    @Test fun `same start and end means never`() = assertFalse(isInSchedule(at(9), at(9), at(9)))

    @Test fun `slider covers one to thirty percent, finely at the dim end`() {
        assertEquals(0.01f, sliderToBrightness(0f), 0.0001f)
        assertEquals(0.30f, sliderToBrightness(1f), 0.0001f)
        assertTrue(sliderToBrightness(0.5f) < 0.10f)
        for (value in listOf(0.01f, 0.02f, 0.1f, 0.3f)) {
            assertEquals(value, sliderToBrightness(brightnessToSlider(value)), 0.0001f)
        }
    }
}
