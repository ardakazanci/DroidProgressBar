package dev.ardakazanci.droidprogress.settings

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

/** Lets the user cast a character and see it perform in real progress bars before applying the choice. */
internal class DroidPickerPanel(initialStyle: DroidStyle) : JPanel(BorderLayout()) {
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

    init {
        val group = ButtonGroup()
        for (card in cards) {
            group.add(card)
            card.addActionListener { selectedStyle = card.style }
        }
        add(createContent(), BorderLayout.NORTH)
        selectedStyle = initialStyle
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

        addRow(JBLabel("Pick your Droid").apply { font = JBFont.h3().asBold() }, row = 0)
        addRow(cardRow, row = 1, top = 12, fill = false)
        addRow(description, row = 2, top = 10)
        addRow(JBLabel("Live preview").apply { font = JBFont.label().asBold() }, row = 3, top = 24)
        addRow(previewRow("Building", buildPreview), row = 4, top = 8)
        addRow(previewRow("Indexing", indexingPreview), row = 5, top = 4)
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

    /** Shows the character being considered, not the saved one, and keeps doing so when the theme changes. */
    private inner class PreviewBar : JProgressBar(0, 100) {
        override fun updateUI() {
            setUI(DroidProgressBarUi { selectedStyle })
        }
    }

    private companion object {
        const val PREVIEW_STEP_MILLIS = 60
    }
}
