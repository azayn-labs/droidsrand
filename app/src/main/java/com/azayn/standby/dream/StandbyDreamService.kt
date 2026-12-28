package com.azayn.standby.dream

import android.service.dreams.DreamService
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.azayn.standby.power.PowerButtonService
import com.azayn.standby.power.StandbySession
import com.azayn.standby.standby.StandbyScreen
import com.azayn.standby.standby.setBrightness

/** Runs [StandbyScreen] as Android's screensaver, supplying the owners Compose normally gets from an activity. */
class StandbyDreamService : DreamService(), LifecycleOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedState = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedState.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedState.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        window.decorView.setViewTreeLifecycleOwner(this)
        window.decorView.setViewTreeSavedStateRegistryOwner(this)
        setContentView(ComposeView(this).apply { setContent { StandbyScreen(onExit = ::exit, onBrightness = window::setBrightness) } })
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        StandbySession.shown()
        // Repairs the power-button watcher if Android stopped it. It may refuse from here; then the next visit to the app does it.
        runCatching { PowerButtonService.sync(this) }
    }

    /** An activity passes changed window attributes on to the system by itself; a screensaver doesn't, so brightness would be ignored. */
    override fun onWindowAttributesChanged(attrs: WindowManager.LayoutParams) {
        super.onWindowAttributesChanged(attrs)
        val decor = window?.peekDecorView() ?: return
        if (decor.isAttachedToWindow) windowManager.updateViewLayout(decor, attrs)
    }

    private fun exit() {
        StandbySession.exited()
        wakeUp()
    }

    override fun onDreamingStopped() {
        StandbySession.hidden()
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        super.onDreamingStopped()
    }

    override fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }
}
