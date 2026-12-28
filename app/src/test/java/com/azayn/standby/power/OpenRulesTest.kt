package com.azayn.standby.power

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRulesTest {
    @Test fun `opens when standby has not been shown`() = assertTrue(shouldOpen(visible = false, hiddenAt = null, now = 100))

    @Test fun `second press while showing does not reopen`() = assertFalse(shouldOpen(true, null, 100))

    @Test fun `also when it was hidden just before the screen went off`() = assertFalse(shouldOpen(false, 1_000, 2_500))

    @Test fun `opens again later`() = assertTrue(shouldOpen(false, 1_000, 5_000))

    @Test fun `sideways either way counts`() {
        assertTrue(isSideways(9.6f, 0.5f))
        assertTrue(isSideways(-9.6f, 0.5f))
        assertTrue("leaning back on a stand", isSideways(6.5f, 0.4f))
    }

    @Test fun `upright, flat and diagonal do not`() {
        assertFalse(isSideways(0.3f, 9.7f))
        assertFalse(isSideways(0.1f, 0.2f))
        assertFalse(isSideways(6.9f, 6.9f))
    }
}
