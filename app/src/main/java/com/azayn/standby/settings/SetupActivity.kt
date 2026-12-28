package com.azayn.standby.settings

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.azayn.standby.R
import com.azayn.standby.dream.StandbyDreamService
import com.azayn.standby.standby.StandbyScreen

class SetupActivity : ComponentActivity() {
    private var ready by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(darkColorScheme()) {
                var preview by rememberSaveable { mutableStateOf(false) }
                if (preview) {
                    BackHandler { preview = false }
                    StandbyScreen(onExit = { preview = false })
                } else {
                    Setup(ready, onOpenSettings = ::openSettings, onPreview = { preview = true })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ready = isSelectedScreensaver(this)
    }

    private fun openSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_DREAM_SETTINGS)) }.onFailure {
            Toast.makeText(this, R.string.setup_settings_missing, Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
private fun Setup(ready: Boolean, onOpenSettings: () -> Unit, onPreview: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(if (ready) R.string.setup_ready else R.string.setup_needed))
            Button(onOpenSettings) { Text(stringResource(R.string.setup_open_settings)) }
            OutlinedButton(onPreview) { Text(stringResource(R.string.setup_preview)) }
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
