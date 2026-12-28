package com.azayn.standby.power

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.azayn.standby.R
import com.azayn.standby.data.Prefs
import com.azayn.standby.settings.SetupActivity

/** Opens [StandbyActivity] when the screen goes off while the phone is charging on its side. */
class PowerButtonService : Service(), SensorEventListener {
    private val sensors by lazy { getSystemService(SensorManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val giveUp = Runnable { sensors.unregisterListener(this) }

    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = onScreenOff()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
        ContextCompat.registerReceiver(
            this, screenOff, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        unregisterReceiver(screenOff)
        handler.removeCallbacks(giveUp)
        sensors.unregisterListener(this)
        super.onDestroy()
    }

    private fun onScreenOff() {
        if (!StandbySession.mayOpen() || !isCharging(this) || !Settings.canDrawOverlays(this)) return
        // The phone may fall asleep before the sensor answers, so hold it awake for a moment.
        getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "standby:open").acquire(SENSOR_WAIT_MILLIS + 2_000)
        sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            handler.postDelayed(giveUp, SENSOR_WAIT_MILLIS)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        handler.removeCallbacks(giveUp)
        sensors.unregisterListener(this)
        if (isSideways(event.values[0], event.values[1])) startActivity(StandbyActivity.overLockScreen(this))
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit

    private fun notification() = NotificationCompat.Builder(this, CHANNEL)
        .also {
            val channel = NotificationChannel(CHANNEL, getString(R.string.power_channel), NotificationManager.IMPORTANCE_MIN)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(getString(R.string.power_notification))
        .setContentIntent(
            PendingIntent.getActivity(this, 0, Intent(this, SetupActivity::class.java), PendingIntent.FLAG_IMMUTABLE),
        )
        .setOngoing(true)
        .build()

    companion object {
        private const val CHANNEL = "power_button"
        private const val NOTIFICATION_ID = 1
        private const val SENSOR_WAIT_MILLIS = 1_000L

        /** Starts or stops the service to match the setting. */
        fun sync(context: Context) {
            val intent = Intent(context, PowerButtonService::class.java)
            if (Prefs(context).powerButton && Settings.canDrawOverlays(context)) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.stopService(intent)
            }
        }
    }
}

fun isCharging(context: Context): Boolean {
    val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    return (battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
}

/** Turns the watcher back on after a restart or an app update. */
class RestartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            PowerButtonService.sync(context)
        }
    }
}
