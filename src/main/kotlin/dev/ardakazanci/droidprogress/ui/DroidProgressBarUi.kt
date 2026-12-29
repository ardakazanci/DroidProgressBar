package dev.ardakazanci.droidprogress.ui

import com.intellij.util.ui.JBUI
import dev.ardakazanci.droidprogress.settings.DroidSettings
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Rectangle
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
        val iconSize = iconSizeFor(track, move)
        if (iconSize.width <= 0 || iconSize.height <= 0) return

        val x = ProgressBarGeometry.determinateX(
            trackX = track.x,
            trackWidth = track.width,
            iconWidth = iconSize.width,
            fraction = progressBar.percentComplete,
        )
        val y = ProgressBarGeometry.centeredY(track.y, track.height, iconSize.height)
        paintDroid(graphics, move, x, y, iconSize)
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
        val iconSize = iconSizeFor(track, move)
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

    private fun iconSizeFor(track: Rectangle, move: DroidMove): Dimension {
        val maximumHeight = minOf(JBUI.scale(ICON_HEIGHT), track.height)
        if (track.width <= 0 || maximumHeight <= 0) return Dimension(0, 0)

        val scale = minOf(track.width / move.canvasWidth, maximumHeight / move.canvasHeight)
        return Dimension(
            (move.canvasWidth * scale).roundToInt().coerceAtLeast(1),
            (move.canvasHeight * scale).roundToInt().coerceAtLeast(1),
        )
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
    }
}
