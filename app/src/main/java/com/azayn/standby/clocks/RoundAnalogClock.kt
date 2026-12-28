package com.azayn.standby.clocks

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

/** [time] is a function so a new second only redraws the clock instead of recomposing it. */
@Composable
fun RoundAnalogClock(time: () -> LocalTime, colors: StandbyColors, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer(cacheSize = 12)
    Canvas(modifier) {
        val radius = size.minDimension / 2
        val angles = handAngles(time())

        repeat(60) { tick ->
            val onHour = tick % 5 == 0
            line(
                tick * 6f, radius * 0.915f, radius * 0.985f, radius * 0.025f,
                if (onHour) colors.primary else colors.faint,
            )
        }

        val numeral = TextStyle(
            color = colors.primary,
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = (radius * 0.24f).toSp(),
        )
        for (hour in 1..12) {
            val text = measurer.measure(hour.toString(), numeral)
            val middle = at(hour * 30f, radius * 0.745f)
            drawText(text, topLeft = middle - Offset(text.size.width / 2f, text.size.height / 2f))
        }

        hand(angles.hour, radius, radius * 0.575f, colors.primary)
        hand(angles.minute, radius, radius * 0.94f, colors.primary)
        drawCircle(colors.primary, radius * 0.05f)

        line(angles.second, -radius * 0.16f, radius * 0.985f, radius * 0.014f, colors.secondHand)
        drawCircle(colors.secondHand, radius * 0.036f)
        drawCircle(Color.Black, radius * 0.016f)
    }
}

/** A thin stem near the hub that widens into a round-ended bar. */
private fun DrawScope.hand(angle: Float, radius: Float, length: Float, color: Color) {
    line(angle, 0f, radius * 0.17f, radius * 0.026f, color)
    val width = radius * 0.08f
    line(angle, radius * 0.17f + width / 2, length - width / 2, width, color)
}

private fun DrawScope.line(angle: Float, from: Float, to: Float, width: Float, color: Color) =
    drawLine(color, at(angle, from), at(angle, to), width, StrokeCap.Round)

private fun DrawScope.at(angle: Float, distance: Float): Offset {
    val radians = Math.toRadians(angle.toDouble())
    return center + Offset((sin(radians) * distance).toFloat(), (-cos(radians) * distance).toFloat())
}
