package dev.ardakazanci.droidprogress.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import dev.ardakazanci.droidprogress.ui.DroidStyle

/** Remembers which Droid the user picked, across projects and restarts. */
@Service(Service.Level.APP)
@State(name = "DroidProgressBarSettings", storages = [Storage("droid-progress-bar.xml")])
internal class DroidSettings : SimplePersistentStateComponent<DroidSettings.Options>(Options()) {
    var style: DroidStyle
        get() = state.style
        set(value) {
            state.style = value
        }

    class Options : BaseState() {
        var style by enum(DroidStyle.DEFAULT)
    }

    companion object {
        fun getInstance(): DroidSettings = service()

        /** Progress bars can be painted before the application is ready, so this falls back to the default. */
        fun currentStyle(): DroidStyle =
            ApplicationManager.getApplication()?.getService(DroidSettings::class.java)?.style ?: DroidStyle.DEFAULT
    }
}
