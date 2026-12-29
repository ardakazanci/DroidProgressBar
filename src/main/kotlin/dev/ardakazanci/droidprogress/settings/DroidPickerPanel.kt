package dev.ardakazanci.droidprogress.settings

import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBFont
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import dev.ardakazanci.droidprogress.ui.DroidProgressBarUi
import dev.ardakazanci.droidprogress.ui.DroidStyle
import java.awt.BorderLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.GridLayout
import javax.swing.ButtonGroup
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JProgressBar
import javax.swing.Timer

/** Lets the user turn the Droid on or off, cast a character, and see it perform in real progress bars before applying. */
internal class DroidPickerPanel(initialStyle: DroidStyle, initiallyShown: Boolean) : JPanel(BorderLayout()) {
    internal val toggle = JBCheckBox("Show the Droid on progress bars", initiallyShown)
    internal val cards = DroidStyle.entries.map(::DroidCard)
    private val description = JBLabel().apply { foreground = UIUtil.getContextHelpForeground() }
    private val buildPreview = PreviewBar()
    private val indexingPreview = PreviewBar().apply { isIndeterminate = true }
    private val rehearsal = Timer(PREVIEW_STEP_MILLIS) { buildPreview.value = (buildPreview.value + 1) % (buildPreview.maximum + 1) }

    var selectedStyle: DroidStyle = initialStyle
        set(value) {
            field = value
            cards.first { it.style == value }.isSelected = true
            description.text = value.description
            repaint()
        }

    var showsDroid: Boolean
        get() = toggle.isSelected
        set(value) {
            toggle.isSelected = value
        }

    init {
        val group = ButtonGroup()
        for (card in cards) {
            group.add(card)
            card.addActionListener { selectedStyle = card.style }
        }
        add(createContent(), BorderLayout.NORTH)
        selectedStyle = initialStyle
        toggle.addItemListener { updateAvailability() }
        updateAvailability()
    }

    private fun updateAvailability() {
        for (component in cards + description) component.isEnabled = showsDroid
        revalidate()
        repaint()
    }

    override fun addNotify() {
        super.addNotify()
        rehearsal.start()
    }

    override fun removeNotify() {
        rehearsal.stop()
        super.removeNotify()
    }

    private fun createContent(): JComponent = JPanel(GridBagLayout()).apply {
        val cardRow = JPanel(GridLayout(1, 0, JBUI.scale(8), 0)).apply { cards.forEach(::add) }

        addRow(toggle, row = 0)
        addRow(JBLabel("Pick your Droid").apply { font = JBFont.h3().asBold() }, row = 1, top = 16)
        addRow(cardRow, row = 2, top = 12, fill = false)
        addRow(description, row = 3, top = 10)
        addRow(JBLabel("Live preview").apply { font = JBFont.label().asBold() }, row = 4, top = 24)
        addRow(previewRow("Building", buildPreview), row = 5, top = 8)
        addRow(previewRow("Indexing", indexingPreview), row = 6, top = 4)
    }

    private fun previewRow(title: String, bar: JProgressBar): JComponent = JPanel(BorderLayout()).apply {
        add(JBLabel(title).apply { preferredSize = JBUI.size(72, 28) }, BorderLayout.WEST)
        add(bar, BorderLayout.CENTER)
    }

    private fun JPanel.addRow(component: JComponent, row: Int, top: Int = 0, fill: Boolean = true) {
        val constraints = GridBagConstraints().apply {
            gridx = 0
            gridy = row
            weightx = 1.0
            anchor = GridBagConstraints.LINE_START
            this.fill = if (fill) GridBagConstraints.HORIZONTAL else GridBagConstraints.NONE
            insets = JBUI.insetsTop(top)
        }
        add(component, constraints)
    }

    /** Shows the choices being considered, not the saved ones, and keeps doing so when the theme changes. */
    private inner class PreviewBar : JProgressBar(0, 100) {
        override fun updateUI() {
            setUI(DroidProgressBarUi { selectedStyle.takeIf { showsDroid } })
        }
    }

    private companion object {
        const val PREVIEW_STEP_MILLIS = 60
    }
}
