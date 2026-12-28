package com.azayn.standby.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherTest {
    private val body = """{"current":{"temperature_2m":23.6,"weather_code":0,"is_day":1},
        "daily":{"temperature_2m_max":[29.4],"temperature_2m_min":[15.6]}}"""

    @Test fun `reference picture`() =
        assertEquals(Weather(23.6, 29.4, 15.6, Sky.CLEAR, isDay = true), parseWeather(body))

    @Test fun `broken or partial answers give nothing`() {
        assertNull(parseWeather("<html>error</html>"))
        assertNull(parseWeather("{}"))
        assertNull(parseWeather("""{"current":{"temperature_2m":1}}"""))
    }

    @Test fun `codes map to skies`() {
        assertEquals(Sky.CLEAR, skyOf(1)); assertEquals(Sky.PARTLY_CLOUDY, skyOf(2)); assertEquals(Sky.CLOUDY, skyOf(3))
        assertEquals(Sky.FOG, skyOf(48)); assertEquals(Sky.RAIN, skyOf(61)); assertEquals(Sky.RAIN, skyOf(82))
        assertEquals(Sky.SNOW, skyOf(75)); assertEquals(Sky.SNOW, skyOf(86)); assertEquals(Sky.STORM, skyOf(95))
    }

    @Test fun `temperatures round and convert`() {
        assertEquals("24°", degrees(23.6, fahrenheit = false))
        assertEquals("74°", degrees(23.6, fahrenheit = true))
        assertEquals("0°", degrees(-0.3, fahrenheit = false))
        assertEquals("\u22125°", degrees(-5.0, fahrenheit = false))
    }

    @Test fun `places parse, with region`() {
        val found = parsePlaces("""{"results":[{"name":"Lyon","country":"France","admin1":"Rhone","latitude":45.75,"longitude":4.85},{"name":"X"}]}""")
        assertEquals(listOf(Place("Lyon", "Rhone, France", 45.75, 4.85)), found)
        assertEquals(emptyList<Place>(), parsePlaces("""{"generationtime_ms":0.5}"""))
    }
}
