package com.azayn.standby.standby

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.azayn.standby.data.NightMode
import kotlinx.coroutines.delay

@Composable
fun rememberNight(mode: NightMode): Boolean {
    if (mode != NightMode.AUTO) return mode == NightMode.ALWAYS
    val context = LocalContext.current
    val lux = remember { arrayOfNulls<Float>(1) }
    var night by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val sensors = context.getSystemService(SensorManager::class.java)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                lux[0] = event.values[0]
            }
            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }
        sensors.getDefaultSensor(Sensor.TYPE_LIGHT)?.let {
            sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose { sensors.unregisterListener(listener) }
    }
    LaunchedEffect(Unit) {
        val detector = NightDetector()
        while (true) {
            night = detector.update(lux[0], SystemClock.elapsedRealtime())
            delay(1_000)
        }
    }
    return night
}

/** Very dim at night, otherwise whatever the phone uses. */
fun Window.setNightBrightness(night: Boolean) {
    attributes = attributes.apply {
        screenBrightness = if (night) 0.02f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
}
