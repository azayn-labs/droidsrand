package com.azayn.standby.clocks

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** [now] should change once a minute; seconds are not shown. */
@Composable
fun PortraitClock(now: LocalDateTime, colors: StandbyColors, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val timePattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm"
    val datePattern = DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM")
    BoxWithConstraints(modifier) {
        val unit = with(LocalDensity.current) { minOf(maxWidth, maxHeight).toSp() }
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                now.format(DateTimeFormatter.ofPattern(timePattern, locale)),
                color = colors.primary, fontFamily = Inter, fontWeight = FontWeight.SemiBold,
                fontSize = unit * 0.32f, maxLines = 1,
            )
            Text(
                now.format(DateTimeFormatter.ofPattern(datePattern, locale)),
                color = colors.accent, fontFamily = Inter, fontWeight = FontWeight.Medium,
                fontSize = unit * 0.06f, maxLines = 1,
            )
        }
    }
}
