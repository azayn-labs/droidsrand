package com.azayn.standby.clocks

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import java.time.LocalTime

/** [time] is a function so a new second only redraws the clock instead of recomposing it. */
@Composable
fun RoundAnalogClock(time: () -> LocalTime, colors: StandbyColors, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer(cacheSize = 12)
    Canvas(modifier) {
        val radius = size.minDimension / 2
        repeat(60) { tick ->
            val color = if (tick % 5 == 0) colors.primary else colors.faint
            ray(tick * 6f, radius * 0.915f, radius * 0.985f, radius * 0.025f, color)
        }
        val numeral = TextStyle(
            color = colors.primary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = (radius * 0.24f).toSp(),
        )
        for (hour in 1..12) centered(measurer.measure("$hour", numeral), at(hour * 30f, radius * 0.745f))
        hands(handAngles(time()), radius, colors)
    }
}
