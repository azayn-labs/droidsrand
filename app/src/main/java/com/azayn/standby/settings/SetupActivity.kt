package com.azayn.standby.settings

import android.app.TimePickerDialog
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.azayn.standby.R
import com.azayn.standby.data.NightMode
import com.azayn.standby.data.Place
import com.azayn.standby.data.Prefs
import com.azayn.standby.data.WeatherSource
import com.azayn.standby.dream.StandbyDreamService
import com.azayn.standby.photos.PhotoStore
import com.azayn.standby.power.PowerButtonService
import com.azayn.standby.power.StandbyActivity
import com.azayn.standby.standby.brightnessToSlider
import com.azayn.standby.standby.setBrightness
import com.azayn.standby.standby.sliderToBrightness
import com.azayn.standby.world.Cities
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

class SetupActivity : ComponentActivity() {
    private var screensaver by mutableStateOf(false)
    private var mayAppearOnTop by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent {
            MaterialTheme(darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(32.dp),
                    ) {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
                        Button({ startActivity(StandbyActivity.preview(this@SetupActivity)) }) {
                            Text(stringResource(R.string.setup_preview))
                        }
                        PowerSection(prefs, mayAppearOnTop, ::askToAppearOnTop)
                        Section(R.string.setup_screensaver) {
                            Text(stringResource(if (screensaver) R.string.setup_screensaver_on else R.string.setup_screensaver_off))
                            OutlinedButton(::openScreensaverSettings) { Text(stringResource(R.string.setup_open_settings)) }
                        }
                        WeatherSection(prefs)
                        PhotoSection()
                        NightSection(prefs, window::setBrightness)
                        CitySection(prefs)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        screensaver = isSelectedScreensaver(this)
        mayAppearOnTop = Settings.canDrawOverlays(this)
        PowerButtonService.sync(this)
    }

    private fun askToAppearOnTop() = open(
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:$packageName".toUri()), R.string.setup_top_missing,
    )

    private fun openScreensaverSettings() = open(Intent(Settings.ACTION_DREAM_SETTINGS), R.string.setup_settings_missing)

    private fun open(intent: Intent, otherwise: Int) {
        runCatching { startActivity(intent) }.onFailure { Toast.makeText(this, otherwise, Toast.LENGTH_LONG).show() }
    }
}

@Composable
private fun Section(title: Int, content: @Composable ColumnScope.() -> Unit) =
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
        content()
    }

@Composable
private fun PowerSection(prefs: Prefs, mayAppearOnTop: Boolean, ask: () -> Unit) = Section(R.string.power_title) {
    val context = LocalContext.current
    var on by remember { mutableStateOf(prefs.powerButton) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.power_explain), Modifier.weight(1f))
        Switch(on, {
            on = it
            prefs.powerButton = it
            PowerButtonService.sync(context)
            if (it && !mayAppearOnTop) ask()
        })
    }
    if (on && !mayAppearOnTop) {
        Text(stringResource(R.string.power_needs_top), color = MaterialTheme.colorScheme.error)
        OutlinedButton(ask) { Text(stringResource(R.string.power_allow)) }
    }
}

@Composable
private fun WeatherSection(prefs: Prefs) = Section(R.string.weather_title) {
    val scope = rememberCoroutineScope()
    var place by remember { mutableStateOf(prefs.place) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(emptyList<Place>()) }
    var note by remember { mutableStateOf<Int?>(null) }
    var fahrenheit by remember { mutableStateOf(prefs.fahrenheit) }
    fun search() {
        if (query.isBlank()) return
        scope.launch {
            val found = WeatherSource.search(query.trim())
            results = found.orEmpty()
            note = if (found == null) R.string.weather_search_failed else R.string.weather_no_match.takeIf { found.isEmpty() }
        }
    }

    Text(place?.let { stringResource(R.string.weather_city, it.name) } ?: stringResource(R.string.weather_no_city))
    OutlinedTextField(
        query, { query = it }, Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.weather_search)) }, singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { search() }),
    )
    note?.let { Text(stringResource(it)) }
    results.forEach { found ->
        Text(
            listOf(found.name, found.region).filter { it.isNotEmpty() }.joinToString(", "),
            Modifier.fillMaxWidth().clickable {
                prefs.place = found
                place = found
                results = emptyList()
                query = ""
            }.padding(vertical = 12.dp),
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(false to "°C", true to "°F").forEach { (value, label) ->
            FilterChip(fahrenheit == value, { fahrenheit = value; prefs.fahrenheit = value }, { Text(label) })
        }
    }
    Text(stringResource(R.string.weather_credit), style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun PhotoSection() = Section(R.string.photos_title) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { PhotoStore(context) }
    var count by remember { mutableIntStateOf(store.all().size) }
    val picker = rememberLauncherForActivityResult(PickMultipleVisualMedia(50)) { uris ->
        scope.launch {
            val added = store.add(uris)
            count = store.all().size
            if (added < uris.size) Toast.makeText(context, R.string.photos_failed, Toast.LENGTH_LONG).show()
        }
    }
    Text(if (count == 0) stringResource(R.string.photos_none) else pluralStringResource(R.plurals.photos_count, count, count))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton({ picker.launch(PickVisualMediaRequest(ImageOnly)) }) { Text(stringResource(R.string.photos_add)) }
        if (count > 0) OutlinedButton({ store.clear(); count = 0 }) { Text(stringResource(R.string.photos_remove)) }
    }
}

@Composable
private fun NightSection(prefs: Prefs, setBrightness: (Float?) -> Unit) = Section(R.string.night_title) {
    var mode by remember { mutableStateOf(prefs.nightMode) }
    var red by remember { mutableStateOf(prefs.nightRed) }
    var start by remember { mutableStateOf(prefs.nightStart) }
    var end by remember { mutableStateOf(prefs.nightEnd) }
    var slider by remember { mutableFloatStateOf(brightnessToSlider(prefs.nightBrightness)) }

    Text(stringResource(R.string.night_when))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            NightMode.AUTO to R.string.night_auto, NightMode.SCHEDULE to R.string.night_schedule,
            NightMode.ALWAYS to R.string.night_always, NightMode.NEVER to R.string.night_never,
        ).forEach { (value, label) ->
            FilterChip(mode == value, { mode = value; prefs.nightMode = value }, { Text(stringResource(label)) })
        }
    }
    if (mode == NightMode.NEVER) return@Section
    if (mode == NightMode.SCHEDULE) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeButton(R.string.night_from, start) { start = it; prefs.nightStart = it }
            TimeButton(R.string.night_until, end) { end = it; prefs.nightEnd = it }
        }
    }

    Text(stringResource(R.string.night_look))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(true to R.string.night_red, false to R.string.night_dim_only).forEach { (value, label) ->
            FilterChip(red == value, { red = value; prefs.nightRed = value }, { Text(stringResource(label)) })
        }
    }

    val percent = (sliderToBrightness(slider) * 100).roundToInt()
    val description = stringResource(R.string.night_brightness, percent)
    Text(description)
    Slider(
        slider,
        onValueChange = {
            slider = it
            setBrightness(sliderToBrightness(it)) // shows the real brightness while dragging
        },
        onValueChangeFinished = {
            prefs.nightBrightness = sliderToBrightness(slider)
            setBrightness(null)
        },
        modifier = Modifier.semantics { contentDescription = description },
    )
    Text(stringResource(R.string.night_brightness_hint), style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun TimeButton(label: Int, time: LocalTime, onPick: (LocalTime) -> Unit) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val shown = time.format(DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a"))
    OutlinedButton({
        TimePickerDialog(context, { _, hour, minute -> onPick(LocalTime.of(hour, minute)) }, time.hour, time.minute, is24Hour).show()
    }) { Text(stringResource(label, shown)) }
}

@Composable
private fun CitySection(prefs: Prefs) = Section(R.string.world_title) {
    var chosen by remember { mutableStateOf(prefs.cities) }
    Text(stringResource(R.string.world_explain))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Cities.forEach { city ->
            FilterChip(city.name in chosen, {
                val next = if (city.name in chosen) chosen - city.name else chosen + city.name
                if (next.isNotEmpty()) {
                    chosen = next
                    prefs.cities = next
                }
            }, { Text(city.name) })
        }
    }
}

/** These setting names are not public API, so a missing value just reads as "not set up". */
private fun isSelectedScreensaver(context: Context): Boolean = runCatching {
    val resolver = context.contentResolver
    val chosen = Settings.Secure.getString(resolver, "screensaver_components").orEmpty()
        .split(',').mapNotNull(ComponentName::unflattenFromString)
    Settings.Secure.getInt(resolver, "screensaver_enabled", 0) == 1 &&
        ComponentName(context, StandbyDreamService::class.java) in chosen
}.getOrDefault(false)
