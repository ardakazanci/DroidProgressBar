package dev.ardakazanci.droidprogress.settings

import com.intellij.openapi.options.SearchableConfigurable
import javax.swing.JComponent

internal class DroidSettingsConfigurable : SearchableConfigurable {
    private var panel: DroidPickerPanel? = null

    override fun getId(): String = ID

    override fun getDisplayName(): String = "Droid Progress Bar"

    override fun createComponent(): JComponent = DroidPickerPanel(DroidSettings.getInstance().style).also { panel = it }

    override fun isModified(): Boolean = panel?.let { it.selectedStyle != DroidSettings.getInstance().style } ?: false

    override fun apply() {
        panel?.let { DroidSettings.getInstance().style = it.selectedStyle }
    }

    override fun reset() {
        panel?.selectedStyle = DroidSettings.getInstance().style
    }

    override fun disposeUIResources() {
        panel = null
    }

    companion object {
        const val ID = "dev.ardakazanci.droidprogress.settings"
    }
}
