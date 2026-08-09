package dev.ardakazanci.droidprogress.ui

import com.intellij.util.ui.JBUI
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Rectangle
import java.awt.RenderingHints
import javax.swing.JComponent
import javax.swing.SwingConstants
import javax.swing.UIManager
import javax.swing.plaf.basic.BasicGraphicsUtils
import javax.swing.plaf.basic.BasicProgressBarUI
import kotlin.math.roundToInt

class DroidProgressBarUi : BasicProgressBarUI() {
    private var wasOpaque = true

    override fun installUI(component: JComponent) {
        wasOpaque = component.isOpaque
        super.installUI(component)
        component.isOpaque = false
    }

    override fun uninstallUI(component: JComponent) {
        component.isOpaque = wasOpaque
        super.uninstallUI(component)
    }

    override fun getPreferredSize(component: JComponent): Dimension {
        val platformSize = super.getPreferredSize(component)
        return Dimension(platformSize.width, maxOf(platformSize.height, JBUI.scale(PREFERRED_HEIGHT)))
    }

    override fun paintDeterminate(graphics: Graphics, component: JComponent) {
        if (!supportsDroidPainting(component)) {
            super.paintDeterminate(graphics, component)
            return
        }

        val track = trackBounds()
        val iconSize = iconSizeFor(track)
        if (iconSize.width <= 0 || iconSize.height <= 0) return

        val x = ProgressBarGeometry.determinateX(
            trackX = track.x,
            trackWidth = track.width,
            iconWidth = iconSize.width,
            fraction = progressBar.percentComplete,
        )
        val y = ProgressBarGeometry.centeredY(track.y, track.height, iconSize.height)
        paintDroid(graphics, x, y, iconSize)
        paintProgressString(graphics, track)
    }

    override fun paintIndeterminate(graphics: Graphics, component: JComponent) {
        if (!supportsDroidPainting(component)) {
            super.paintIndeterminate(graphics, component)
            return
        }

        val track = trackBounds()
        val iconSize = iconSizeFor(track)
        if (iconSize.width <= 0 || iconSize.height <= 0) return

        val x = ProgressBarGeometry.centeredX(track.x, track.width, iconSize.width)
        val y = ProgressBarGeometry.centeredY(track.y, track.height, iconSize.height)
        paintDroid(graphics, x, y, iconSize)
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

    private fun iconSizeFor(track: Rectangle): Dimension {
        val sourceWidth = DroidProgressAssets.loaderIcon.iconWidth
        val sourceHeight = DroidProgressAssets.loaderIcon.iconHeight
        val maximumHeight = minOf(JBUI.scale(ICON_HEIGHT), track.height)
        if (sourceWidth <= 0 || sourceHeight <= 0 || track.width <= 0 || maximumHeight <= 0) {
            return Dimension(0, 0)
        }

        val scale = minOf(
            track.width.toDouble() / sourceWidth,
            maximumHeight.toDouble() / sourceHeight,
        )
        return Dimension(
            (sourceWidth * scale).roundToInt().coerceAtLeast(1),
            (sourceHeight * scale).roundToInt().coerceAtLeast(1),
        )
    }

    private fun paintDroid(graphics: Graphics, x: Int, y: Int, iconSize: Dimension) {
        val copy = graphics.create() as? Graphics2D ?: return
        try {
            copy.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            copy.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            copy.drawImage(
                DroidProgressAssets.loaderIcon.image,
                x,
                y,
                iconSize.width,
                iconSize.height,
                progressBar,
            )
        } finally {
            copy.dispose()
        }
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
