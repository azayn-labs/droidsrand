package com.azayn.standby.clocks

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import java.time.LocalTime

@Composable
fun SquareAnalogClock(time: () -> LocalTime, colors: StandbyColors, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer(cacheSize = 4)
    Canvas(modifier) {
        val half = size.minDimension / 2
        // Clipping cuts slanted ticks flush with the square's edge.
        clipRect(center.x - half, center.y - half, center.x + half, center.y + half) {
            repeat(60) { tick ->
                val angle = tick * 6f
                val edge = roundedSquareRadius(angle, half)
                val (length, color) = when {
                    tick % 15 == 0 -> half * 0.2f to colors.primary
                    tick % 5 == 0 -> half * 0.33f to colors.primary
                    else -> half * 0.11f to colors.faint
                }
                ray(angle, edge - length, edge + half * 0.02f, half * 0.017f, color, StrokeCap.Butt)
            }
        }
        val numeral = TextStyle(
            color = colors.primary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = (half * 0.29f).toSp(),
        )
        for (hour in listOf(3, 6, 9, 12)) centered(measurer.measure("$hour", numeral), at(hour * 30f, half * 0.6f))
        hands(handAngles(time()), half, colors)
    }
}
