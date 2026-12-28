package com.azayn.standby.data

import org.json.JSONException
import org.json.JSONObject
import kotlin.math.roundToInt

enum class Sky { CLEAR, PARTLY_CLOUDY, CLOUDY, FOG, RAIN, SNOW, STORM }

/** Temperatures in Celsius. */
data class Weather(val now: Double, val high: Double, val low: Double, val sky: Sky, val isDay: Boolean)

data class Place(val name: String, val region: String, val latitude: Double, val longitude: Double)

/** Null when the answer is not a usable forecast. */
fun parseWeather(body: String): Weather? = try {
    val json = JSONObject(body)
    val current = json.getJSONObject("current")
    val daily = json.getJSONObject("daily")
    Weather(
        now = current.getDouble("temperature_2m"),
        high = daily.getJSONArray("temperature_2m_max").getDouble(0),
        low = daily.getJSONArray("temperature_2m_min").getDouble(0),
        sky = skyOf(current.getInt("weather_code")),
        isDay = current.getInt("is_day") == 1,
    )
} catch (_: JSONException) {
    null
}

/** WMO weather codes, as Open-Meteo sends them. */
fun skyOf(code: Int): Sky = when (code) {
    0, 1 -> Sky.CLEAR
    2 -> Sky.PARTLY_CLOUDY
    45, 48 -> Sky.FOG
    in 51..67, in 80..82 -> Sky.RAIN
    in 71..77, 85, 86 -> Sky.SNOW
    in 95..99 -> Sky.STORM
    else -> Sky.CLOUDY
}

fun degrees(celsius: Double, fahrenheit: Boolean): String {
    val value = (if (fahrenheit) celsius * 9 / 5 + 32 else celsius).roundToInt()
    return (if (value < 0) "\u2212${-value}" else "$value") + "°"
}

fun parsePlaces(body: String): List<Place> = try {
    val results = JSONObject(body).optJSONArray("results")
    (0 until (results?.length() ?: 0)).mapNotNull { i ->
        val item = results!!.getJSONObject(i)
        if (!item.has("latitude") || !item.has("longitude")) return@mapNotNull null
        val region = listOf(item.optString("admin1"), item.optString("country")).filter { it.isNotEmpty() }
        Place(item.getString("name"), region.joinToString(", "), item.getDouble("latitude"), item.getDouble("longitude"))
    }
} catch (_: JSONException) {
    emptyList()
}
