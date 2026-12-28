package com.azayn.standby.data

import android.content.Context
import androidx.core.content.edit
import com.azayn.standby.world.DefaultCities
import java.time.LocalTime

enum class NightMode { AUTO, SCHEDULE, ALWAYS, NEVER }

/** Everything Standby remembers. */
class Prefs(context: Context) {
    private val store = context.getSharedPreferences("standby", Context.MODE_PRIVATE)

    var powerButton: Boolean
        get() = store.getBoolean("power_button", false)
        set(value) = store.edit { putBoolean("power_button", value) }

    var nightMode: NightMode
        get() = NightMode.entries.firstOrNull { it.name == store.getString("night", null) } ?: NightMode.AUTO
        set(value) = store.edit { putString("night", value.name) }

    var nightStart: LocalTime
        get() = LocalTime.ofSecondOfDay(store.getInt("night_start", 22 * 60) * 60L)
        set(value) = store.edit { putInt("night_start", value.hour * 60 + value.minute) }

    var nightEnd: LocalTime
        get() = LocalTime.ofSecondOfDay(store.getInt("night_end", 7 * 60) * 60L)
        set(value) = store.edit { putInt("night_end", value.hour * 60 + value.minute) }

    /** False keeps the normal colours at night and only dims. */
    var nightRed: Boolean
        get() = store.getBoolean("night_red", true)
        set(value) = store.edit { putBoolean("night_red", value) }

    /** Screen brightness at night, 0 to 1. */
    var nightBrightness: Float
        get() = store.getFloat("night_brightness", 0.02f)
        set(value) = store.edit { putFloat("night_brightness", value) }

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
