package com.azayn.standby.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Open-Meteo: no key and no account. Only the chosen city's position or the typed name is sent. */
object WeatherSource {
    suspend fun forecast(place: Place): String? = get(
        "https://api.open-meteo.com/v1/forecast?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=temperature_2m,weather_code,is_day&daily=temperature_2m_max,temperature_2m_min" +
            "&timezone=auto&forecast_days=1",
    )?.takeIf { parseWeather(it) != null }

    /** Null means the search itself failed; an empty list means nothing matched. */
    suspend fun search(name: String): List<Place>? = get(
        "https://geocoding-api.open-meteo.com/v1/search?count=6&name=" + URLEncoder.encode(name, "UTF-8"),
    )?.let(::parsePlaces)

    private suspend fun get(url: String): String? = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            try {
                if (connection.responseCode == 200) connection.inputStream.bufferedReader().readText() else null
            } finally {
                connection.disconnect()
            }
        } catch (_: IOException) {
            null
        }
    }
}
