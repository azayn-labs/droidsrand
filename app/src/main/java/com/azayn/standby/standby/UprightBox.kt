package com.azayn.standby.standby

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.OrientationEventListener
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Constraints

/** Keeps [content] upright however the phone is held, even with auto-rotate off. */
@Composable
fun UprightBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val turn = contentRotation(phoneAngle(), displayRotation())
    val sideways = turn % 180 != 0
    Box(
        modifier.layout { measurable, constraints ->
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val placeable = measurable.measure(
                if (sideways) Constraints.fixed(height, width) else Constraints.fixed(width, height),
            )
            layout(width, height) {
                placeable.placeWithLayer((width - placeable.width) / 2, (height - placeable.height) / 2) {
                    rotationZ = turn.toFloat()
                }
            }
        },
    ) { content() }
}

@Composable
private fun phoneAngle(): Int {
    val context = LocalContext.current
    val view = LocalView.current
    // Until the sensor reports, assume the system already has it right.
    var angle by remember { mutableIntStateOf((360 - view.displayDegrees()) % 360) }
    DisposableEffect(context) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(degrees: Int) {
                angle = snapAngle(degrees, angle)
            }
        }
        listener.enable()
        onDispose { listener.disable() }
    }
    return angle
}

@Composable
private fun displayRotation(): Int {
    val view = LocalView.current
    var degrees by remember { mutableIntStateOf(view.displayDegrees()) }
    DisposableEffect(view) {
        val manager = view.context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayChanged(displayId: Int) {
                degrees = view.displayDegrees()
            }
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
        }
        manager.registerDisplayListener(listener, view.handler)
        degrees = view.displayDegrees()
        onDispose { manager.unregisterDisplayListener(listener) }
    }
    return degrees
}

private fun View.displayDegrees() = (display?.rotation ?: 0) * 90
