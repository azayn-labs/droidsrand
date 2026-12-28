package com.azayn.standby.world

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.azayn.standby.R
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** [now] should change once a minute. [cities] must not be empty. */
@Composable
fun WorldClock(now: LocalDateTime, cities: List<City>, selected: City, colors: StandbyColors, modifier: Modifier = Modifier) {
    val here = ZoneId.systemDefault()
    val instant = remember(now, here) { now.atZone(here).toInstant() }
    val sun = remember(instant) { sunPosition(instant) }
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm"
    val formatter = remember(pattern) { DateTimeFormatter.ofPattern(pattern) }
    val zone = ZoneId.of(selected.zone)
    val offset = cityOffset(instant, zone, here)
    val day = stringResource(
        when {
            offset.days < 0 -> R.string.world_yesterday
            offset.days > 0 -> R.string.world_tomorrow
            else -> R.string.world_today
        },
    )

    BoxWithConstraints(modifier.fillMaxSize()) {
        val unit = with(LocalDensity.current) { maxHeight.toSp() }
        Canvas(Modifier.fillMaxSize()) {
            val columns = WorldMap[0].length
            val step = minOf(size.width * 0.8f / columns, size.height * 0.84f / WorldMap.size)
            val left = size.width * 0.93f - step * columns
            val top = (size.height - step * WorldMap.size) / 2
            fun place(lat: Double, lon: Double) =
                Offset(left + ((lon + 180) / MAP_STEP * step).toFloat(), top + ((MAP_TOP - lat) / MAP_STEP * step).toFloat())

            WorldMap.forEachIndexed { row, dots ->
                val lat = MAP_TOP - (row + 0.5) * MAP_STEP
                dots.forEachIndexed { column, dot ->
                    if (dot == '#') {
                        val lon = -180 + (column + 0.5) * MAP_STEP
                        val color = if (isDaylight(lat, lon, sun)) colors.primary.copy(alpha = 0.85f) else colors.faint
                        drawCircle(color, step * 0.33f, place(lat, lon))
                    }
                }
            }

            val line = Path()
            val lowest = MAP_TOP - WorldMap.size * MAP_STEP.toDouble()
            for (lon in -180..180 step 2) {
                val point = place(terminatorLatitude(lon.toDouble(), sun).coerceIn(lowest, MAP_TOP.toDouble()), lon.toDouble())
                if (lon == -180) line.moveTo(point.x, point.y) else line.lineTo(point.x, point.y)
            }
            drawPath(line, colors.secondary.copy(alpha = 0.7f), style = Stroke(step * 0.16f))

            cities.forEach { city ->
                val point = place(city.latitude, city.longitude)
                if (city == selected) drawCircle(colors.highlight.copy(alpha = 0.55f), step * 1.7f, point)
                drawCircle(colors.highlight, step * if (city == selected) 0.8f else 0.65f, point)
            }
        }

        Box(Modifier.fillMaxSize().padding(start = maxHeight * 0.17f, top = maxHeight * 0.1f, bottom = maxHeight * 0.1f)) {
            Text(
                now.format(formatter), color = colors.primary, fontFamily = Inter,
                fontWeight = FontWeight.SemiBold, fontSize = unit * 0.06f,
            )
            Column(Modifier.align(Alignment.BottomStart)) {
                Text(
                    selected.name, color = colors.highlight, fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold, fontSize = unit * 0.065f,
                )
                Text(
                    instant.atZone(zone).format(formatter), color = colors.primary, fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold, fontSize = unit * 0.2f, lineHeight = unit * 0.23f,
                )
                Text(
                    stringResource(R.string.world_offset, day, hoursLabel(offset.minutes)),
                    color = colors.secondary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = unit * 0.06f,
                )
            }
        }
    }
}
