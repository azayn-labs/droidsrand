package com.azayn.standby.standby

private const val DARK_LUX = 3f
private const val BRIGHT_LUX = 10f
private const val HOLD_MILLIS = 5_000L

/** Decides day or night from the light sensor. Slow on purpose, so shadows and lamps don't make it flicker. */
class NightDetector {
    private var night = false
    private var changingSince: Long? = null

    /** Call regularly, even without a new reading: the sensor stays silent while the light is steady. */
    fun update(lux: Float?, now: Long): Boolean {
        val wantsChange = lux != null && if (night) lux > BRIGHT_LUX else lux < DARK_LUX
        if (!wantsChange) {
            changingSince = null
            return night
        }
        val since = changingSince ?: now.also { changingSince = it }
        if (now - since >= HOLD_MILLIS) {
            night = !night
            changingSince = null
        }
        return night
    }
}
