package com.azayn.standby.spike

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.Settings
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** THROWAWAY: records how the phone treats the screensaver. */
object ProbeLog {
    private val format = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")

    private fun file(context: Context) = File(context.filesDir, "probe.log")

    fun add(context: Context, line: String) =
        file(context).appendText("${LocalDateTime.now().format(format)}  $line\n")

    fun read(context: Context): String =
        file(context).takeIf { it.exists() }?.readText().orEmpty()

    fun clear(context: Context) {
        file(context).delete()
    }

    fun charger(context: Context): String {
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return when (val plugged = battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) {
            0 -> "not charging"
            BatteryManager.BATTERY_PLUGGED_AC -> "wired (AC)"
            BatteryManager.BATTERY_PLUGGED_USB -> "wired (USB)"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "wireless"
            BatteryManager.BATTERY_PLUGGED_DOCK -> "dock"
            else -> "other ($plugged)"
        }
    }

    fun locked(context: Context): Boolean =
        context.getSystemService(KeyguardManager::class.java).isKeyguardLocked

    fun autoRotate(context: Context): Boolean =
        Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
}
