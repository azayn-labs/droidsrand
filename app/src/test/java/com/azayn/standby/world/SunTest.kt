package com.azayn.standby.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class SunTest {
    private fun sun(text: String) = sunPosition(Instant.parse(text))

    @Test fun `overhead latitude follows the seasons`() {
        assertEquals(23.4, sun("2026-06-21T12:00:00Z").latitude, 0.3)
        assertEquals(-23.4, sun("2026-12-21T12:00:00Z").latitude, 0.3)
        assertEquals(0.0, sun("2026-03-20T15:00:00Z").latitude, 1.0)
    }

    @Test fun `overhead longitude follows the clock`() {
        assertEquals(0.0, sun("2026-06-21T12:00:00Z").longitude, 5.0)
        assertEquals(90.0, sun("2026-06-21T06:00:00Z").longitude, 5.0)
        assertEquals(-90.0, sun("2026-06-21T18:00:00Z").longitude, 5.0)
    }

    @Test fun `noon in london is day there and night in auckland`() {
        val sun = sun("2026-06-21T12:00:00Z")
        assertTrue(isDaylight(51.5, 0.0, sun))
        assertFalse(isDaylight(-36.8, 174.8, sun))
    }

    @Test fun `polar day and polar night`() {
        val june = sun("2026-06-21T00:00:00Z")
        assertTrue(isDaylight(80.0, 0.0, june))
        assertFalse(isDaylight(-80.0, 0.0, june))
    }

    @Test fun `the line separates day from night, even at the equinox`() {
        for (day in listOf("2026-06-21", "2026-12-21", "2026-03-20", "2026-09-23")) {
            val sun = sun("${day}T09:00:00Z")
            for (lon in -170..170 step 20) {
                val lat = terminatorLatitude(lon.toDouble(), sun)
                assertTrue(lat in -90.0..90.0)
                if (lat in -85.0..85.0) {
                    assertTrue("$day $lon", isDaylight(lat + 2, lon.toDouble(), sun) != isDaylight(lat - 2, lon.toDouble(), sun))
                }
            }
        }
    }

    private val berlin = ZoneId.of("Europe/Berlin")
    private fun offset(zone: String, at: String) = cityOffset(Instant.parse(at), ZoneId.of(zone), berlin)

    @Test fun `reference picture, new york is six hours behind`() =
        assertEquals(CityOffset(0, -360), offset("America/New_York", "2026-12-28T13:34:00Z"))

    @Test fun `tomorrow in sydney, yesterday in los angeles`() {
        assertEquals(1, offset("Australia/Sydney", "2026-12-28T20:00:00Z").days)
        assertEquals(-1, offset("America/Los_Angeles", "2026-12-28T00:30:00Z").days)
    }

    @Test fun `half hour zones`() {
        assertEquals("+4:30", hoursLabel(offset("Asia/Kolkata", "2026-12-28T12:00:00Z").minutes))
        assertEquals("\u22126", hoursLabel(-360))
        assertEquals("\u22123:30", hoursLabel(-210))
        assertEquals("+0", hoursLabel(0))
    }

    @Test fun `map is complete and puts land where it belongs`() {
        assertEquals(30, WorldMap.size)
        WorldMap.forEach { assertEquals(80, it.length) }
        fun land(lat: Double, lon: Double) = WorldMap[((MAP_TOP - lat) / MAP_STEP).toInt()][((lon + 180) / MAP_STEP).toInt()] == '#'
        assertTrue(land(50.0, 10.0)); assertTrue(land(-25.0, 135.0)); assertFalse(land(0.0, -150.0))
    }

    @Test fun `bundled cities have valid zones and places`() = Cities.forEach {
        ZoneId.of(it.zone)
        assertTrue(it.latitude in -56.0..80.0 && it.longitude in -180.0..180.0)
    }
}
