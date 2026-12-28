package com.azayn.standby.data

import android.content.Context
import androidx.core.content.edit
import com.azayn.standby.world.DefaultCities

enum class NightMode { AUTO, ALWAYS, NEVER }

/** Everything Standby remembers. */
class Prefs(context: Context) {
    private val store = context.getSharedPreferences("standby", Context.MODE_PRIVATE)

    var powerButton: Boolean
        get() = store.getBoolean("power_button", false)
        set(value) = store.edit { putBoolean("power_button", value) }

    var nightMode: NightMode
        get() = NightMode.entries.firstOrNull { it.name == store.getString("night", null) } ?: NightMode.AUTO
        set(value) = store.edit { putString("night", value.name) }

    var fahrenheit: Boolean
        get() = store.getBoolean("fahrenheit", false)
        set(value) = store.edit { putBoolean("fahrenheit", value) }

    var cities: Set<String>
        get() = store.getStringSet("cities", null)?.toSet() ?: DefaultCities
        set(value) = store.edit { putStringSet("cities", value) }

    /** Changing the place forgets the old place's weather. */
    var place: Place?
        get() = store.getString("place_name", null)?.let {
            Place(it, "", store.getString("place_lat", "0")!!.toDouble(), store.getString("place_lon", "0")!!.toDouble())
        }
        set(value) = store.edit {
            putString("place_name", value?.name)
            putString("place_lat", value?.latitude?.toString())
            putString("place_lon", value?.longitude?.toString())
            remove("weather"); remove("weather_at")
        }

    val weatherBody: String? get() = store.getString("weather", null)
    val weatherAt: Long get() = store.getLong("weather_at", 0)

    fun saveWeather(body: String, at: Long) = store.edit { putString("weather", body); putLong("weather_at", at) }

    /** The screen last swiped to in each stack, by name so reordering screens is harmless. */
    fun position(stack: String): String? = store.getString("position_$stack", null)
    fun savePosition(stack: String, name: String) = store.edit { putString("position_$stack", name) }
}
