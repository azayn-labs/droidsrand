package com.azayn.standby.standby

import org.junit.Assert.assertEquals
import org.junit.Test

class RotationTest {
    @Test fun `upright phone needs no turn`() = assertEquals(0, contentRotation(0, 0))

    @Test fun `fold7 sideways with auto-rotate off`() = assertEquals(270, contentRotation(90, 0))

    @Test fun `fold7 sideways after the system already rotated`() = assertEquals(0, contentRotation(90, 270))

    @Test fun `sideways the other way`() {
        assertEquals(90, contentRotation(270, 0))
        assertEquals(0, contentRotation(270, 90))
    }

    @Test fun `system rotated the wrong way round`() = assertEquals(180, contentRotation(90, 90))

    @Test fun `angle snaps to the nearest side`() {
        assertEquals(90, snapAngle(97, 0))
        assertEquals(270, snapAngle(262, 0))
        assertEquals(0, snapAngle(352, 90))
        assertEquals(0, snapAngle(8, 90))
    }

    @Test fun `near a diagonal the current side is kept`() {
        assertEquals(0, snapAngle(50, 0))
        assertEquals(90, snapAngle(40, 90))
    }

    @Test fun `flat or upside down keeps the current side`() {
        assertEquals(90, snapAngle(-1, 90))
        assertEquals(270, snapAngle(180, 270))
    }
}
