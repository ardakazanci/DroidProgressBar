package dev.ardakazanci.droidprogress.ui

import com.intellij.openapi.progress.util.ColorProgressBar
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import dev.ardakazanci.droidprogress.settings.DroidSettings
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Rectangle
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import javax.swing.JComponent
import javax.swing.SwingConstants
import javax.swing.UIManager
import javax.swing.plaf.ComponentUI
import javax.swing.plaf.basic.BasicGraphicsUtils
import javax.swing.plaf.basic.BasicProgressBarUI
import kotlin.math.roundToInt

class DroidProgressBarUi internal constructor(
    private val currentStyle: () -> DroidStyle?,
) : BasicProgressBarUI() {
    private var wasOpaque = true
    private var animation: DroidAnimation? = null

    /** The IDE's own style, installed only while the Droid is turned off or does not suit the bar. */
    private var ideUi: ComponentUI? = null
    private var isIdeUiPainting = false

    constructor() : this(DroidSettings::currentStyle)

    override fun installUI(component: JComponent) {
        wasOpaque = component.isOpaque
        super.installUI(component)
        component.isOpaque = false
        animation = DroidAnimation(component)
    }

    override fun uninstallUI(component: JComponent) {
        animation?.stop()
        animation = null
        ideUi?.uninstallUI(component)
        ideUi = null
        component.isOpaque = wasOpaque
        super.uninstallUI(component)
    }

    override fun getPreferredSize(component: JComponent): Dimension {
        // The IDE's style measures itself while painting. A thin bar still asks for the Droid's height otherwise,
        // so that it can grow back when there is room.
        if (isIdeUiPainting || !suitsDroid(component)) {
            selectIdeUi(component)?.getPreferredSize(component)?.let { return it }
        }
        val platformSize = super.getPreferredSize(component)
        return Dimension(platformSize.width, maxOf(platformSize.height, JBUI.scale(PREFERRED_HEIGHT)))
    }

    /** The Droid requests its own frames, and the IDE's style runs its own timer. */
    override fun startAnimationTimer() = Unit

    override fun paint(graphics: Graphics, component: JComponent) {
        val ideUi = selectIdeUi(component)
        if (ideUi == null) {
            super.paint(graphics, component)
            return
        }

        isIdeUiPainting = true
        try {
            ideUi.paint(graphics, component)
        } finally {
            isIdeUiPainting = false
        }
    }

    /** Switches between the Droid and the IDE's style, and returns the latter while it is in use. */
    private fun selectIdeUi(component: JComponent): ComponentUI? {
        val needsIdeUi = !suitsDroid(component) || isTooThin()
        val current = ideUi
        if (needsIdeUi && current == null) {
            animation?.stop()
            ideUi = createIdeProgressBarUi(component).also { it.installUI(component) }
        } else if (!needsIdeUi && current != null) {
            ideUi = null
            current.uninstallUI(component)
            // Uninstalling also removes the shared border and colors.
            installDefaults()
            component.isOpaque = false
        }
        return ideUi
    }

    override fun paintDeterminate(graphics: Graphics, component: JComponent) {
        val move = currentStyle()?.determinateMove ?: return
        val track = trackBounds()
        if (track.width <= 0 || track.height <= 0) return

        // The Droid stands on the line, and the two are centered together.
        val lineHeight = minOf(JBUI.scale(LINE_HEIGHT), track.height)
        val iconSize = iconSizeFor(track.width, track.height - lineHeight, move)
        val y = ProgressBarGeometry.centeredY(track.y, track.height, iconSize.height + lineHeight)
        paintLine(graphics, Rectangle(track.x, y + iconSize.height, track.width, lineHeight))

        val x = ProgressBarGeometry.determinateX(
            trackX = track.x,
            trackWidth = track.width,
            iconWidth = iconSize.width,
            fraction = progressBar.percentComplete,
        )
        if (iconSize.height > 0) paintDroid(graphics, move, x, y, iconSize)
        paintProgressString(graphics, track)
    }

    override fun paintIndeterminate(graphics: Graphics, component: JComponent) {
        val move = currentStyle()?.indeterminateMove ?: return
        val track = trackBounds()
        val iconSize = iconSizeFor(track.width, track.height, move)
        if (iconSize.width <= 0 || iconSize.height <= 0) return

        val x = ProgressBarGeometry.centeredX(track.x, track.width, iconSize.width)
        val y = ProgressBarGeometry.centeredY(track.y, track.height, iconSize.height)
        paintDroid(graphics, move, x, y, iconSize)
        paintProgressString(graphics, track)
    }

    private fun suitsDroid(component: JComponent): Boolean = currentStyle() != null &&
        progressBar.orientation == SwingConstants.HORIZONTAL && component.componentOrientation.isLeftToRight

    /** A bar without a height has not been laid out yet, so it does not count as thin. */
    private fun isTooThin(): Boolean =
        progressBar.height > 0 && trackBounds().height < JBUI.scale(MINIMUM_DROID_HEIGHT)

    private fun trackBounds(): Rectangle {
        val insets = progressBar.insets
        return Rectangle(
            insets.left,
            insets.top,
            (progressBar.width - insets.left - insets.right).coerceAtLeast(0),
            (progressBar.height - insets.top - insets.bottom).coerceAtLeast(0),
        )
    }

    private fun iconSizeFor(availableWidth: Int, availableHeight: Int, move: DroidMove): Dimension {
        val maximumHeight = minOf(JBUI.scale(ICON_HEIGHT), availableHeight)
        if (availableWidth <= 0 || maximumHeight <= 0) return Dimension(0, 0)

        val scale = minOf(availableWidth / move.canvasWidth, maximumHeight / move.canvasHeight)
        return Dimension(
            (move.canvasWidth * scale).roundToInt().coerceAtLeast(1),
            (move.canvasHeight * scale).roundToInt().coerceAtLeast(1),
        )
    }

    private fun paintLine(graphics: Graphics, line: Rectangle) {
        val copy = graphics.create() as? Graphics2D ?: return
        try {
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            copy.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)

            val fillWidth = ProgressBarGeometry.fillWidth(line.width, progressBar.percentComplete)
            for ((width, color) in listOf(line.width.toDouble() to TRACK_COLOR, fillWidth to fillColor())) {
                copy.color = color
                copy.fill(
                    RoundRectangle2D.Double(
                        line.x.toDouble(),
                        line.y.toDouble(),
                        width,
                        line.height.toDouble(),
                        line.height.toDouble(),
                        line.height.toDouble(),
                    ),
                )
            }
        } finally {
            copy.dispose()
        }
    }

    /**
     * The test runner reports its result through the progress bar: newer IDEs set the status property, and
     * older ones set one of the [ColorProgressBar] colors as the foreground. Like the IDE's own progress bar,
     * this accepts both and compares colors by identity, so other foreground colors keep the normal fill.
     */
    private fun fillColor(): Color {
        val status = progressBar.getClientProperty(STATUS_KEY)
        val foreground = progressBar.foreground
        return when {
            status == "failed" || foreground === ColorProgressBar.RED -> FAILED_COLOR
            status == "passed" || foreground === ColorProgressBar.GREEN -> PASSED_COLOR
            status == "warning" || foreground === ColorProgressBar.YELLOW -> WARNING_COLOR
            else -> FILL_COLOR
        }
    }

    private fun paintDroid(graphics: Graphics, move: DroidMove, x: Int, y: Int, iconSize: Dimension) {
        DroidPainter.paint(
            graphics = graphics,
            move = move,
            phase = DroidAnimation.currentPhase(),
            x = x.toDouble(),
            y = y.toDouble(),
            height = iconSize.height.toDouble(),
        )
        animation?.requestNextFrame()
    }

    private fun paintProgressString(graphics: Graphics, track: Rectangle) {
        if (!progressBar.isStringPainted) return

        val copy = graphics.create() as? Graphics2D ?: return
        try {
            val text = progressBar.string
            copy.font = progressBar.font
            val placement = getStringPlacement(copy, text, track.x, track.y, track.width, track.height)

            copy.color = UIManager.getColor("Label.foreground") ?: progressBar.foreground
            BasicGraphicsUtils.drawString(progressBar, copy, text, placement.x.toFloat(), placement.y.toFloat())
        } finally {
            copy.dispose()
        }
    }

    companion object {
        private const val PREFERRED_HEIGHT = 28

        /** Leaves 13 px for the Droid above the line. Below that, its limbs and eyes blur together. */
        private const val MINIMUM_DROID_HEIGHT = 16
        private const val ICON_HEIGHT = 24
        private const val LINE_HEIGHT = 3

        // ProgressBarUtil.STATUS_KEY, which does not exist in 2024.2.
        private const val STATUS_KEY = "ProgressBar.status"

        // The same theme keys and defaults as the IDE's own progress bar.
        private val TRACK_COLOR = JBColor.namedColor("ProgressBar.trackColor", JBColor(0xC4C4C4, 0x555555))
        private val FILL_COLOR = JBColor.namedColor("ProgressBar.progressColor", JBColor(0x808080, 0xA0A0A0))
        private val PASSED_COLOR = JBColor.namedColor("ProgressBar.passedColor", JBColor(0x34B171, 0x008F50))
        private val FAILED_COLOR = JBColor.namedColor("ProgressBar.failedColor", JBColor(0xD64F4F, 0xE74848))
        private val WARNING_COLOR = JBColor.namedColor("ProgressBar.warningColor", JBColor(0xF0A732, 0xD9A343))
    }
}
