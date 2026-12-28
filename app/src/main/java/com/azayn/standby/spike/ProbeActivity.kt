package com.azayn.standby.spike

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** THROWAWAY: opens screensaver settings and shares the probe log. */
class ProbeActivity : Activity() {
    private lateinit var log: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        log = TextView(this).apply { setTextIsSelectable(true) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(button("1. Open screen saver settings") { openSettings() })
            addView(button("2. Share results") { share() })
            addView(button("Clear results") { ProbeLog.clear(context); refresh() })
            addView(log)
        }
        setContentView(ScrollView(this).apply { addView(column) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun refresh() {
        log.text = ProbeLog.read(this).ifEmpty { "No screen saver runs recorded yet." }
    }

    private fun openSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_DREAM_SETTINGS)) }.onFailure {
            ProbeLog.add(this, "Screen saver settings could not be opened: $it")
            Toast.makeText(this, "Open Settings > Display > Screen saver", Toast.LENGTH_LONG).show()
            refresh()
        }
    }

    private fun share() {
        val body = "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}\n" +
            ProbeLog.read(this)
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body)
        startActivity(Intent.createChooser(send, null))
    }
}
