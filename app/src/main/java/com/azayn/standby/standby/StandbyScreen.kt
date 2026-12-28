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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.azayn.standby.clocks.CondensedClock
import com.azayn.standby.clocks.Coral
import com.azayn.standby.clocks.FloatClock
import com.azayn.standby.clocks.PortraitClock
import com.azayn.standby.clocks.RoundAnalogClock
import com.azayn.standby.clocks.SquareAnalogClock
import com.azayn.standby.clocks.Violet
import com.azayn.standby.data.Prefs
import com.azayn.standby.photos.PhotoPage
import com.azayn.standby.photos.PhotoStore
import com.azayn.standby.widgets.MonthCalendar
import com.azayn.standby.widgets.WeatherWidget
import com.azayn.standby.world.Cities
import com.azayn.standby.world.WorldClock
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

private enum class Page { WIDGETS, PHOTOS, CLOCKS }
private enum class LeftWidget { ROUND, SQUARE, CONDENSED }
private enum class RightWidget { MONTH, WEATHER }
private enum class FullClock { FLOAT_VIOLET, FLOAT_CORAL, WORLD, CONDENSED }

/** The whole standby experience. Knows nothing about what is hosting it. */
@Composable
fun StandbyScreen(onExit: () -> Unit, onBrightness: (Float?) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000 - System.currentTimeMillis() % 1000)
        }
    }
    val minute by remember { derivedStateOf { now.truncatedTo(ChronoUnit.MINUTES) } }
    val night = rememberNight(prefs, minute.toLocalTime())
    val red = remember { prefs.nightRed }
    LaunchedEffect(night) { onBrightness(if (night) prefs.nightBrightness else null) }
    var taps by remember { mutableIntStateOf(0) }
    val exit by rememberUpdatedState(onExit)

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures(onDoubleTap = { exit() }, onTap = { taps++ }) },
    ) {
        UprightBox(Modifier.fillMaxSize()) {
            val shift = burnInShift(minute.toLocalDate().toEpochDay() * 1440 + minute.hour * 60 + minute.minute)
            BoxWithConstraints(Modifier.fillMaxSize().offset(shift.x.dp, shift.y.dp)) {
                val colors = if (night && red) NightColors else DayColors
                if (maxWidth > maxHeight * 1.3f) {
                    Landscape(prefs, { now }, minute, taps, colors)
                } else {
                    PortraitClock(minute, colors, Modifier.fillMaxSize())
                }
            }
        }
    }
}

/** Sideways swipes change page; up and down swipes change what is on it. A tap picks the next world city. */
@Composable
private fun Landscape(prefs: Prefs, now: () -> LocalDateTime, minute: LocalDateTime, taps: Int, colors: StandbyColors) {
    val context = LocalContext.current
    val photos = remember { PhotoStore(context).all() }
    val pages = remember { Page.entries.filter { it != Page.PHOTOS || photos.isNotEmpty() } }
    val cities = remember { Cities.filter { it.name in prefs.cities }.ifEmpty { listOf(Cities.first()) } }

    val state = rememberSavedPager(prefs, "page", pages)
    HorizontalPager(state, Modifier.fillMaxSize(), flingBehavior = easyFling(state)) { index ->
        when (pages[index]) {
            Page.WIDGETS -> Widgets(prefs, now, minute, colors)
            Page.PHOTOS -> PhotoPage(photos, minute, colors, Modifier.fillMaxSize())
            Page.CLOCKS -> Stack(prefs, "clock", FullClock.entries, Modifier.fillMaxSize()) { clock ->
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val inset = Modifier.fillMaxSize().padding(horizontal = maxHeight * 0.2f, vertical = maxHeight * 0.13f)
                    when (clock) {
                        FullClock.FLOAT_VIOLET -> FloatClock(minute.toLocalTime(), Violet, colors, inset)
                        FullClock.FLOAT_CORAL -> FloatClock(minute.toLocalTime(), Coral, colors, inset)
                        FullClock.WORLD -> WorldClock(minute, cities, cities[taps % cities.size], colors)
                        FullClock.CONDENSED -> CondensedClock({ now().toLocalTime() }, colors, ring = false, inset)
                    }
                }
            }
        }
    }
}

@Composable
private fun Widgets(prefs: Prefs, now: () -> LocalDateTime, minute: LocalDateTime, colors: StandbyColors) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val margin = maxHeight * 0.1f
        val inset = Modifier.fillMaxSize().padding(vertical = margin)
        Row(
            Modifier.fillMaxSize().padding(horizontal = margin * 1.2f),
            horizontalArrangement = Arrangement.spacedBy(margin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Stack(prefs, "left", LeftWidget.entries, Modifier.weight(1f).fillMaxHeight()) { widget ->
                when (widget) {
                    LeftWidget.ROUND -> RoundAnalogClock({ now().toLocalTime() }, colors, inset)
                    LeftWidget.SQUARE -> SquareAnalogClock({ now().toLocalTime() }, colors, inset)
                    LeftWidget.CONDENSED -> CondensedClock({ now().toLocalTime() }, colors, ring = true, inset)
                }
            }
            Stack(prefs, "right", RightWidget.entries, Modifier.weight(1f).fillMaxHeight()) { widget ->
                when (widget) {
                    RightWidget.MONTH -> MonthCalendar(minute.toLocalDate(), colors, inset)
                    RightWidget.WEATHER -> WeatherWidget(prefs, minute, colors, inset)
                }
            }
        }
    }
}

@Composable
private fun <T : Enum<T>> Stack(
    prefs: Prefs, name: String, items: List<T>, modifier: Modifier, content: @Composable (T) -> Unit,
) {
    val state = rememberSavedPager(prefs, name, items)
    VerticalPager(state, modifier, flingBehavior = easyFling(state)) { content(items[it]) }
}

/** Flicks aren't recognised reliably inside turned content, so a short drag is enough to change page. */
@Composable
private fun easyFling(state: PagerState) = PagerDefaults.flingBehavior(state, snapPositionalThreshold = 0.15f)

@Composable
private fun <T : Enum<T>> rememberSavedPager(prefs: Prefs, name: String, items: List<T>): PagerState {
    val start = remember { items.indexOfFirst { it.name == prefs.position(name) }.coerceAtLeast(0) }
    val state = rememberPagerState(start) { items.size }
    LaunchedEffect(state) {
        snapshotFlow { state.settledPage }.collect { prefs.savePosition(name, items[it].name) }
    }
    return state
}
