package com.azayn.standby.clocks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialTurnTest {
    @Test fun `the digit facing you is centred and full size`() {
        assertEquals(0f, dialPose(0f).offset, 0.001f)
        assertEquals(1f, dialPose(0f).height, 0.001f)
    }

    @Test fun `one step away is fully off screen, below or above`() {
        // Digits fill 74% of the screen, so its edge is 0.68 digit heights from the middle.
        assertTrue(dialPose(1f).run { offset - height / 2 } > 0.68f)
        assertTrue(dialPose(-1f).run { offset + height / 2 } < -0.68f)
    }

    @Test fun `digits flatten as they turn away`() {
        assertTrue(dialPose(0.5f).height < 1f)
        assertEquals(dialPose(0.5f).height, dialPose(-0.5f).height, 0.001f)
        assertTrue(dialPose(1f).height > 0.3f)
    }

    @Test fun `only changed digits turn, matched from the right`() {
        assertEquals(listOf(false, false, false, true), changedSlots("1923", "1924"))
        assertEquals(listOf(true, true, true, true), changedSlots("959", "1000"))
        assertEquals(listOf(false, false, true, true), changedSlots("1959", "1900"))
        assertEquals(listOf(false, false, false, false), changedSlots("941", "941"))
    }
}
