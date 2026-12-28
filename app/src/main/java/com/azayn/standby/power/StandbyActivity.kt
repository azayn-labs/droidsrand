package com.azayn.standby.power

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.azayn.standby.standby.StandbyScreen
import com.azayn.standby.standby.setNightBrightness

/** Standby as a normal full-screen page: over the lock screen after a power press, or as a preview. */
class StandbyActivity : ComponentActivity() {
    private val closer = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val overLockScreen = intent.getBooleanExtra(OVER_LOCK_SCREEN, false)
        if (overLockScreen) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        val closeOn = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (overLockScreen) closeOn.addAction(Intent.ACTION_POWER_DISCONNECTED)
        ContextCompat.registerReceiver(this, closer, closeOn, ContextCompat.RECEIVER_NOT_EXPORTED)
        setContent {
            StandbyScreen(
                onExit = {
                    StandbySession.exited()
                    finish()
                },
                onNight = window::setNightBrightness,
            )
        }
    }

    override fun onStart() {
        super.onStart()
        StandbySession.shown()
    }

    override fun onStop() {
        StandbySession.hidden() // does nothing after a double-tap exit
        super.onStop()
    }

    override fun onDestroy() {
        unregisterReceiver(closer)
        super.onDestroy()
    }

    companion object {
        private const val OVER_LOCK_SCREEN = "over_lock_screen"

        fun preview(context: Context) = Intent(context, StandbyActivity::class.java)

        fun overLockScreen(context: Context): Intent = Intent(context, StandbyActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .putExtra(OVER_LOCK_SCREEN, true)
    }
}
