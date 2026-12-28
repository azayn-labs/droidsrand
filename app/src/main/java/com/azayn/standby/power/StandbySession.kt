package com.azayn.standby.power

import android.os.SystemClock

/** Whether Standby is on screen in this process, whichever way it was started. Main thread only. */
object StandbySession {
    private var visible = false
    private var hiddenAt: Long? = null

    fun shown() {
        visible = true
    }

    fun hidden() {
        if (visible) hiddenAt = SystemClock.elapsedRealtime()
        visible = false
    }

    /** Someone double-tapped out: the next power press should open Standby again straight away. */
    fun exited() {
        visible = false
        hiddenAt = null
    }

    fun mayOpen(): Boolean = shouldOpen(visible, hiddenAt, SystemClock.elapsedRealtime())
}
