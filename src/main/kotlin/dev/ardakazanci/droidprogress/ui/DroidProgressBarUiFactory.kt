package dev.ardakazanci.droidprogress.ui

import javax.swing.JComponent
import javax.swing.plaf.ComponentUI

internal class DroidProgressBarUiFactory private constructor() {
    companion object {
        @JvmStatic
        @Suppress("UNUSED_PARAMETER")
        fun createUI(component: JComponent): ComponentUI = DroidProgressBarUi()
    }
}
