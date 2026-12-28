package com.azayn.standby.standby

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.azayn.standby.clocks.PortraitClock
import com.azayn.standby.clocks.RoundAnalogClock
import com.azayn.standby.widgets.MonthCalendar
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/** The whole standby experience. Knows nothing about what is hosting it. */
@Composable
fun StandbyScreen(onExit: () -> Unit, modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000 - System.currentTimeMillis() % 1000)
        }
    }
    val minute by remember { derivedStateOf { now.truncatedTo(ChronoUnit.MINUTES) } }
    val today by remember { derivedStateOf { now.toLocalDate() } }
    val exit by rememberUpdatedState(onExit)
    val colors = DayColors

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { exit() }) },
    ) {
        UprightBox(Modifier.fillMaxSize()) {
            val shift = burnInShift(minute.toLocalDate().toEpochDay() * 1440 + minute.hour * 60 + minute.minute)
            BoxWithConstraints(Modifier.fillMaxSize().offset(shift.x.dp, shift.y.dp)) {
                if (maxWidth > maxHeight * 1.3f) {
                    val margin = maxHeight * 0.1f
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = margin * 1.2f, vertical = margin),
                        horizontalArrangement = Arrangement.spacedBy(margin),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoundAnalogClock({ now.toLocalTime() }, colors, Modifier.weight(1f).fillMaxHeight())
                        MonthCalendar(today, colors, Modifier.weight(1f).fillMaxHeight())
                    }
                } else {
                    PortraitClock(minute, colors, Modifier.fillMaxSize())
                }
            }
        }
    }
}
