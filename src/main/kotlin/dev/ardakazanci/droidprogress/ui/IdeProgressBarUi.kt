package dev.ardakazanci.droidprogress.ui

import javax.swing.JComponent
import javax.swing.UIDefaults
import javax.swing.UIManager
import javax.swing.plaf.ComponentUI
import javax.swing.plaf.basic.BasicProgressBarUI

/**
 * Creates the progress bar style that the current theme would use without this plugin.
 *
 * The plugin registers itself in the user defaults, so the theme's own entry stays in the look and feel defaults.
 */
internal fun createIdeProgressBarUi(component: JComponent): ComponentUI {
    val themeStyle = UIManager.getLookAndFeelDefaults()[PROGRESS_BAR_UI_KEY] ?: return BasicProgressBarUI()
    val defaults = UIDefaults().apply {
        put(PROGRESS_BAR_UI_KEY, themeStyle)
        put("ClassLoader", DroidProgressBarUi::class.java.classLoader)
    }
    return defaults.getUI(component) ?: BasicProgressBarUI()
}
