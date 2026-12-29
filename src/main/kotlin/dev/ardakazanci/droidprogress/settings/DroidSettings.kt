package dev.ardakazanci.droidprogress.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import dev.ardakazanci.droidprogress.ui.DroidStyle

/** Remembers whether to show the Droid and which one the user picked, across projects and restarts. */
@Service(Service.Level.APP)
@State(name = "DroidProgressBarSettings", storages = [Storage("droid-progress-bar.xml")])
internal class DroidSettings : SimplePersistentStateComponent<DroidSettings.Options>(Options()) {
    var style: DroidStyle
        get() = state.style
        set(value) {
            state.style = value
        }

    var showsDroid: Boolean
        get() = state.showsDroid
        set(value) {
            state.showsDroid = value
        }

    class Options : BaseState() {
        var showsDroid by property(true)
        var style by enum(DroidStyle.DEFAULT)
    }

    companion object {
        fun getInstance(): DroidSettings = service()

        /**
         * The picked character, or null while the Droid is turned off.
         *
         * Progress bars can be painted before the application is ready, so this falls back to the default.
         */
        fun currentStyle(): DroidStyle? {
            val settings = ApplicationManager.getApplication()?.getService(DroidSettings::class.java)
                ?: return DroidStyle.DEFAULT
            return settings.style.takeIf { settings.showsDroid }
        }
    }
}
