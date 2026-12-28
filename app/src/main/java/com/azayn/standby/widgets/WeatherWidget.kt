package com.azayn.standby.widgets

import android.text.format.DateUtils
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.azayn.standby.R
import com.azayn.standby.data.Prefs
import com.azayn.standby.data.Sky
import com.azayn.standby.data.WeatherSource
import com.azayn.standby.data.degrees
import com.azayn.standby.data.parseWeather
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

private const val REFRESH = 30 * DateUtils.MINUTE_IN_MILLIS
private const val RETRY = 2 * DateUtils.MINUTE_IN_MILLIS
private const val STALE = 2 * DateUtils.HOUR_IN_MILLIS

/** [now] only makes the "updated" note keep up; it should change once a minute. */
@Composable
fun WeatherWidget(prefs: Prefs, now: LocalDateTime, colors: StandbyColors, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val place = remember { prefs.place }
    var body by remember { mutableStateOf(prefs.weatherBody) }
    LaunchedEffect(place) {
        if (place == null) return@LaunchedEffect
        while (true) {
            val age = System.currentTimeMillis() - prefs.weatherAt
            if (age in 0 until REFRESH) {
                delay(REFRESH - age)
            } else {
                val fresh = WeatherSource.forecast(place)
                if (fresh != null) {
                    prefs.saveWeather(fresh, System.currentTimeMillis())
                    body = fresh
                } else {
                    delay(RETRY)
                }
            }
        }
    }
    val weather = remember(body) { body?.let(::parseWeather) }

    BoxWithConstraints(modifier) {
        val unit = with(LocalDensity.current) { minOf(maxHeight, maxWidth).toSp() }
        val iconSize = maxHeight * 0.12f
        if (place == null || weather == null) {
            Text(
                stringResource(if (place == null) R.string.weather_choose_city else R.string.weather_waiting),
                Modifier.align(Alignment.Center).padding(maxHeight * 0.1f),
                color = colors.secondary, fontFamily = Inter, fontSize = unit * 0.07f, lineHeight = unit * 0.1f,
                textAlign = TextAlign.Center,
            )
            return@BoxWithConstraints
        }
        Column(Modifier.fillMaxSize().padding(start = maxWidth * 0.08f), verticalArrangement = Arrangement.Center) {
            Line(place.name, colors.primary, unit * 0.1f)
            Line(degrees(weather.now, prefs.fahrenheit), colors.primary, unit * 0.42f)
            Canvas(Modifier.size(iconSize)) { sky(weather.sky, weather.isDay, colors) }
            Line(stringResource(skyName(weather.sky, weather.isDay)), colors.primary, unit * 0.09f)
            Line(
                "↑ ${degrees(weather.high, prefs.fahrenheit)}  ↓ ${degrees(weather.low, prefs.fahrenheit)}",
                colors.primary, unit * 0.09f,
            )
            if (remember(now, body) { System.currentTimeMillis() - prefs.weatherAt } > STALE) {
                val time = DateUtils.formatDateTime(context, prefs.weatherAt, DateUtils.FORMAT_SHOW_TIME)
                Line(stringResource(R.string.weather_updated, time), colors.secondary, unit * 0.055f)
            }
        }
    }
}

@Composable
private fun Line(text: String, color: Color, size: TextUnit) = Text(
    text, color = color, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = size,
    lineHeight = size * 1.15f, maxLines = 1, overflow = TextOverflow.Ellipsis,
)

private fun skyName(sky: Sky, isDay: Boolean) = when (sky) {
    Sky.CLEAR -> if (isDay) R.string.sky_sunny else R.string.sky_clear
    Sky.PARTLY_CLOUDY -> R.string.sky_partly_cloudy
    Sky.CLOUDY -> R.string.sky_cloudy
    Sky.FOG -> R.string.sky_fog
    Sky.RAIN -> R.string.sky_rain
    Sky.SNOW -> R.string.sky_snow
    Sky.STORM -> R.string.sky_storm
}

private fun DrawScope.sky(sky: Sky, isDay: Boolean, colors: StandbyColors) {
    val s = size.minDimension
    fun p(x: Float, y: Float) = Offset(x * s, y * s)
    val light = if (colors.isNight || !isDay) colors.primary else Color(0xFFFFD60A)

    fun sunOrMoon(middle: Offset, radius: Float) {
        drawCircle(light, radius, middle)
        if (isDay) {
            repeat(8) {
                val angle = Math.toRadians(it * 45.0)
                val way = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(light, middle + way * (radius * 1.5f), middle + way * (radius * 1.95f), s * 0.07f, StrokeCap.Round)
            }
        } else {
            drawCircle(Color.Black, radius * 0.85f, middle + Offset(radius * 0.5f, -radius * 0.3f))
        }
    }

    fun cloud(dy: Float) {
        // A black rim separates the cloud from the sun behind it.
        for ((color, grow) in listOf(Color.Black to 0.05f, colors.primary to 0f)) {
            drawCircle(color, s * (0.17f + grow), p(0.3f, 0.6f + dy))
            drawCircle(color, s * (0.24f + grow), p(0.5f, 0.5f + dy))
            drawCircle(color, s * (0.18f + grow), p(0.72f, 0.59f + dy))
            drawRect(color, p(0.3f, 0.55f + dy - grow), Size(s * 0.42f, s * (0.22f + 2 * grow)))
        }
    }

    fun drops(length: Float) = listOf(0.32f, 0.52f, 0.72f).forEach {
        drawLine(colors.primary, p(it, 0.8f), p(it - length * 0.4f, 0.8f + length), s * 0.06f, StrokeCap.Round)
    }

    when (sky) {
        Sky.CLEAR -> sunOrMoon(p(0.5f, 0.5f), s * if (isDay) 0.22f else 0.36f)
        Sky.PARTLY_CLOUDY -> { sunOrMoon(p(0.66f, 0.34f), s * 0.17f); cloud(0.1f) }
        Sky.CLOUDY -> cloud(0f)
        Sky.RAIN -> { cloud(-0.12f); drops(0.16f) }
        Sky.SNOW -> { cloud(-0.12f); drops(0.001f) }
        Sky.STORM -> {
            cloud(-0.12f)
            val bolt = androidx.compose.ui.graphics.Path().apply {
                moveTo(s * 0.55f, s * 0.68f); lineTo(s * 0.44f, s * 0.84f); lineTo(s * 0.56f, s * 0.84f); lineTo(s * 0.46f, s)
            }
            drawPath(bolt, light, style = Stroke(s * 0.06f, cap = StrokeCap.Round))
        }
        Sky.FOG -> listOf(0.3f, 0.5f, 0.7f).forEach {
            drawLine(colors.primary, p(0.12f, it), p(0.88f, it), s * 0.07f, StrokeCap.Round)
        }
    }
}
