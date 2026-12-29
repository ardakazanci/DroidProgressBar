package dev.ardakazanci.droidprogress.ui

import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import dev.ardakazanci.droidprogress.settings.DroidSettings
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Rectangle
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import javax.swing.JComponent
import javax.swing.SwingConstants
import javax.swing.UIManager
import javax.swing.plaf.basic.BasicGraphicsUtils
import javax.swing.plaf.basic.BasicProgressBarUI
import kotlin.math.roundToInt

class DroidProgressBarUi internal constructor(
    private val currentStyle: () -> DroidStyle,
) : BasicProgressBarUI() {
    private var wasOpaque = true
    private var animation: DroidAnimation? = null
    private var isSwingTimerRunning = false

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
        component.isOpaque = wasOpaque
        super.uninstallUI(component)
    }

    override fun getPreferredSize(component: JComponent): Dimension {
        val platformSize = super.getPreferredSize(component)
        return Dimension(platformSize.width, maxOf(platformSize.height, JBUI.scale(PREFERRED_HEIGHT)))
    }

    /** The Droid requests its own frames, so the Swing timer is only needed for the fallback painting. */
    override fun startAnimationTimer() {
        if (supportsDroidPainting(progressBar)) return
        super.startAnimationTimer()
        isSwingTimerRunning = true
    }

    override fun stopAnimationTimer() {
        super.stopAnimationTimer()
        isSwingTimerRunning = false
    }

    override fun paintDeterminate(graphics: Graphics, component: JComponent) {
        if (!supportsDroidPainting(component)) {
            super.paintDeterminate(graphics, component)
            return
        }

        val move = currentStyle().determinateMove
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
        if (!supportsDroidPainting(component)) {
            // The orientation may have changed after the bar became indeterminate.
            if (!isSwingTimerRunning && component.isShowing) startAnimationTimer()
            super.paintIndeterminate(graphics, component)
            return
        }

        val move = currentStyle().indeterminateMove
        val track = trackBounds()
        val iconSize = iconSizeFor(track.width, track.height, move)
        if (iconSize.width <= 0 || iconSize.height <= 0) return

        val x = ProgressBarGeometry.centeredX(track.x, track.width, iconSize.width)
        val y = ProgressBarGeometry.centeredY(track.y, track.height, iconSize.height)
        paintDroid(graphics, move, x, y, iconSize)
        paintProgressString(graphics, track)
    }

    private fun supportsDroidPainting(component: JComponent): Boolean =
        progressBar.orientation == SwingConstants.HORIZONTAL && component.componentOrientation.isLeftToRight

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
            for ((width, color) in listOf(line.width.toDouble() to TRACK_COLOR, fillWidth to FILL_COLOR)) {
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
        private const val ICON_HEIGHT = 24
        private const val LINE_HEIGHT = 3

        // The same theme keys and defaults as the IDE's own progress bar.
        private val TRACK_COLOR = JBColor.namedColor("ProgressBar.trackColor", JBColor(0xC4C4C4, 0x555555))
        private val FILL_COLOR = JBColor.namedColor("ProgressBar.progressColor", JBColor(0x808080, 0xA0A0A0))
    }
}
