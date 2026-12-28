package com.azayn.standby.spike

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.OrientationEventListener
import android.widget.TextView
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** THROWAWAY: shows live readings while Android runs it as a screensaver. */
class ProbeDreamService : DreamService(), SensorEventListener {
    private val handler = Handler(Looper.getMainLooper())
    private val sensors by lazy { getSystemService(SensorManager::class.java) }
    private lateinit var text: TextView
    private lateinit var gestures: GestureDetector
    private lateinit var orientation: OrientationEventListener

    private var angle = -1
    private var lux: Float? = null
    private var minLux = Float.MAX_VALUE
    private var maxLux = 0f
    private var gesture = "none yet"
    private var brightness = 0.5f
    private val rotationsSeen = linkedSetOf<Int>()
    private val anglesSeen = sortedSetOf<Int>()
    private val gesturesSeen = linkedSetOf<String>()

    private val tick = object : Runnable {
        override fun run() {
            render()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        text = TextView(this).apply {
            setBackgroundColor(Color.BLACK)
            setTextColor(Color.WHITE)
            textSize = 20f
            gravity = Gravity.CENTER
        }
        gestures = GestureDetector(this, GestureCallbacks())
        orientation = object : OrientationEventListener(this) {
            override fun onOrientationChanged(degrees: Int) {
                angle = degrees
                if (degrees >= 0) anglesSeen += (degrees + 45) / 90 * 90 % 360
            }
        }
        setContentView(text)
        applyBrightness()
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        ProbeLog.add(
            this,
            "START charger=${ProbeLog.charger(this)} locked=${ProbeLog.locked(this)} " +
                "autoRotate=${ProbeLog.autoRotate(this)} rotation=${displayDegrees()}",
        )
        sensors.getDefaultSensor(Sensor.TYPE_LIGHT)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        orientation.enable()
        handler.post(tick)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(tick)
        sensors.unregisterListener(this)
        orientation.disable()
        val light = if (lux == null) "no readings" else "$minLux..$maxLux"
        ProbeLog.add(
            this,
            "STOP  charger=${ProbeLog.charger(this)} screenRotations=$rotationsSeen " +
                "phoneAngles=$anglesSeen lux=$light gestures=$gesturesSeen",
        )
        super.onDreamingStopped()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        gestures.onTouchEvent(event)
        return super.dispatchTouchEvent(event)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val value = event.values[0]
        lux = value
        minLux = minOf(minLux, value)
        maxLux = maxOf(maxLux, value)
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit

    private fun displayDegrees() = (text.display?.rotation ?: 0) * 90

    private fun applyBrightness() {
        window.attributes = window.attributes.apply { screenBrightness = brightness }
    }

    private fun render() {
        rotationsSeen += displayDegrees()
        text.text = """
            ${LocalTime.now().truncatedTo(ChronoUnit.SECONDS)}

            Screen rotation: ${displayDegrees()}°   Phone angle: $angle°
            Auto-rotate: ${if (ProbeLog.autoRotate(this)) "on" else "off"}
            Light: ${lux ?: "no reading"} lux
            Charger: ${ProbeLog.charger(this)}
            Locked: ${ProbeLog.locked(this)}
            Last gesture: $gesture
            Brightness: ${(brightness * 100).toInt()}%

            Swipe up/down: brightness.  Double-tap: exit.
        """.trimIndent()
    }

    private fun onGesture(name: String) {
        gesture = name
        gesturesSeen += name
        render()
    }

    private inner class GestureCallbacks : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true

        override fun onDoubleTap(e: MotionEvent): Boolean {
            onGesture("double-tap")
            wakeUp()
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
            if (abs(vx) > abs(vy)) {
                onGesture(if (vx > 0) "swipe right" else "swipe left")
            } else {
                brightness = (brightness + if (vy < 0) 0.2f else -0.2f).coerceIn(0.01f, 1f)
                applyBrightness()
                onGesture(if (vy < 0) "swipe up" else "swipe down")
            }
            return true
        }
    }
}
