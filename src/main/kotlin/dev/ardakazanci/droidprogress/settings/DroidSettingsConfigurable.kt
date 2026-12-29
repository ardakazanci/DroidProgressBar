package dev.ardakazanci.droidprogress.settings

import com.intellij.openapi.options.SearchableConfigurable
import dev.ardakazanci.droidprogress.ui.refreshProgressBars
import javax.swing.JComponent

internal class DroidSettingsConfigurable : SearchableConfigurable {
    private var panel: DroidPickerPanel? = null

    override fun getId(): String = ID

    override fun getDisplayName(): String = "Droid Progress Bar"

    override fun createComponent(): JComponent {
        val settings = DroidSettings.getInstance()
        return DroidPickerPanel(settings.style, settings.showsDroid).also { panel = it }
    }

    override fun isModified(): Boolean {
        val panel = panel ?: return false
        val settings = DroidSettings.getInstance()
        return panel.selectedStyle != settings.style || panel.showsDroid != settings.showsDroid
    }

    override fun apply() {
        val panel = panel ?: return
        val settings = DroidSettings.getInstance()
        settings.style = panel.selectedStyle
        settings.showsDroid = panel.showsDroid
        refreshProgressBars()
    }

    override fun reset() {
        val settings = DroidSettings.getInstance()
        panel?.selectedStyle = settings.style
        panel?.showsDroid = settings.showsDroid
    }

    override fun disposeUIResources() {
        panel = null
    }

    companion object {
        const val ID = "dev.ardakazanci.droidprogress.settings"
    }
}
