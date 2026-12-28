package com.azayn.standby.clocks

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.azayn.standby.standby.Condensed
import com.azayn.standby.standby.StandbyColors
import java.time.LocalTime

/** Hour (no leading zero on a 12-hour clock) and two-digit minute. */
fun clockParts(time: LocalTime, is24Hour: Boolean): Pair<String, String> {
    val hour = if (is24Hour) "%02d".format(time.hour) else "${(time.hour + 11) % 12 + 1}"
    return hour to "%02d".format(time.minute)
}

/** Tall narrow digits. With [ring], ticks around a rounded square fade behind the current second. */
@Composable
fun CondensedClock(time: () -> LocalTime, colors: StandbyColors, ring: Boolean, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer(cacheSize = 8)
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    Canvas(modifier) {
        val now = time()
        val half = size.minDimension / 2
        if (ring) {
            repeat(60) { tick ->
                val age = (now.second - tick).mod(60) / 59f
                val color = lerp(colors.secondary, colors.faint.copy(alpha = 0.35f), age)
                val edge = roundedSquareRadius(tick * 6f, half)
                ray(tick * 6f, edge - half * 0.1f, edge - half * 0.02f, half * 0.022f, color, StrokeCap.Butt)
            }
        }

        val (hour, minute) = clockParts(now, is24Hour)
        val room = if (ring) half * 1.6f else size.width
        fun style(px: Float) = TextStyle(color = colors.primary, fontFamily = Condensed, fontSize = px.toSp())
        // Bebas Neue: capitals are 0.7 of the font size tall. Measure once, then shrink to fit the width.
        val wanted = (if (ring) half * 1.0f else size.height * 0.86f) / 0.7f
        val probe = measurer.measure(hour, style(wanted)).size.width + measurer.measure(minute, style(wanted)).size.width
        val scale = minOf(1f, room / (probe + wanted * 0.2f))
        val px = wanted * scale
        val left = measurer.measure(hour, style(px))
        val right = measurer.measure(minute, style(px))
        val gap = px * 0.2f
        val start = center.x - (left.size.width + gap + right.size.width) / 2
        // Centre the digits themselves, not the line box around them.
        val top = center.y - (left.firstBaseline - px * 0.35f)
        drawText(left, topLeft = Offset(start, top))
        drawText(right, topLeft = Offset(start + left.size.width + gap, top))
        val colon = start + left.size.width + gap / 2 - px * 0.01f
        drawCircle(colors.primary, px * 0.058f, Offset(colon, center.y - px * 0.17f))
        drawCircle(colors.primary, px * 0.058f, Offset(colon, center.y + px * 0.17f))
    }
}
