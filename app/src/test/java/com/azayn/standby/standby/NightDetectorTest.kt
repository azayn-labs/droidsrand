package com.azayn.standby.standby

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NightDetectorTest {
    private val detector = NightDetector()

    @Test fun `dark must last five seconds`() {
        assertFalse(detector.update(1f, 0))
        assertFalse(detector.update(1f, 4_900))
        assertTrue(detector.update(1f, 5_000))
    }

    @Test fun `a passing shadow does not switch`() {
        detector.update(1f, 0)
        detector.update(50f, 3_000)
        assertFalse(detector.update(1f, 6_000))
    }

    @Test fun `light in between the limits changes nothing`() {
        detector.update(1f, 0); detector.update(1f, 5_000)
        assertTrue(detector.update(6f, 60_000))
        assertTrue(detector.update(6f, 120_000))
    }

    @Test fun `lasting light returns to day`() {
        detector.update(1f, 0); detector.update(1f, 5_000)
        assertTrue(detector.update(40f, 10_000))
        assertFalse(detector.update(40f, 15_000))
    }

    @Test fun `no reading yet means day`() = assertFalse(detector.update(null, 99_000))
}
