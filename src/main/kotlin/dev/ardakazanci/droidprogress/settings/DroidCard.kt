package dev.ardakazanci.droidprogress.settings

import com.intellij.ui.JBColor
import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import dev.ardakazanci.droidprogress.ui.DroidAnimation
import dev.ardakazanci.droidprogress.ui.DroidMove
import dev.ardakazanci.droidprogress.ui.DroidPainter
import dev.ardakazanci.droidprogress.ui.DroidStyle
import java.awt.BasicStroke
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import javax.swing.JToggleButton

/** A selectable stage for one character. The Droid performs while its card is selected, hovered, or focused. */
internal class DroidCard(val style: DroidStyle) : JToggleButton(style.title) {
    private val animation = DroidAnimation(this)

    init {
        isOpaque = false
        isContentAreaFilled = false
        isBorderPainted = false
        isFocusPainted = false
        isRolloverEnabled = true
        cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        toolTipText = style.description
        getAccessibleContext().accessibleDescription = style.description
    }

    override fun getPreferredSize(): Dimension = JBUI.size(116, 124)

    override fun getMinimumSize(): Dimension = preferredSize

    override fun paintComponent(graphics: Graphics) {
        val copy = graphics.create() as? Graphics2D ?: return
        try {
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            copy.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
            paintStage(copy)
            paintDroid(copy)
            paintTitle(copy)
        } finally {
            copy.dispose()
        }
    }

    private fun paintStage(graphics: Graphics2D) {
        val strokeWidth = JBUI.scale(if (isSelected || isFocusOwner) 2 else 1).toDouble()
        val arc = JBUI.scale(12).toDouble()
        val outline = RoundRectangle2D.Double(
            strokeWidth / 2,
            strokeWidth / 2,
            width - strokeWidth,
            height - strokeWidth,
            arc,
            arc,
        )
        graphics.color = if (isSelected || model.isRollover) ACTIVE_BACKGROUND else IDLE_BACKGROUND
        graphics.fill(outline)
        graphics.color = when {
            isFocusOwner -> JBUI.CurrentTheme.Focus.focusColor()
            isSelected -> SELECTED_BORDER
            else -> JBColor.border()
        }
        graphics.stroke = BasicStroke(strokeWidth.toFloat())
        graphics.draw(outline)
    }

    private fun paintDroid(graphics: Graphics2D) {
        val performing = isSelected || model.isRollover || isFocusOwner
        val move = if (performing) performedMove() else style.determinateMove
        val phase = if (performing) DroidAnimation.currentPhase() else move.restPhase

        val stageWidth = width - JBUI.scale(8)
        val scale = minOf(JBUI.scale(DROID_HEIGHT) / move.canvasHeight, stageWidth / move.canvasWidth)
        val droidWidth = move.canvasWidth * scale
        val droidHeight = move.canvasHeight * scale
        DroidPainter.paint(
            graphics = graphics,
            move = move,
            phase = phase,
            x = (width - droidWidth) / 2,
            y = JBUI.scale(FLOOR_Y) - droidHeight,
            height = droidHeight,
        )
        if (performing) animation.requestNextFrame()
    }

    /** Characters with two moves show both, switching after every second loop. */
    private fun performedMove(): DroidMove {
        val loop = System.nanoTime() / 1_000_000 / DroidAnimation.LOOP_MILLIS
        return if (loop / 2 % 2 == 0L) style.determinateMove else style.indeterminateMove
    }

    private fun paintTitle(graphics: Graphics2D) {
        GraphicsUtil.setupAntialiasing(graphics)
        graphics.font = if (isSelected) font.deriveFont(Font.BOLD) else font
        graphics.color = UIUtil.getLabelForeground()
        val metrics = graphics.fontMetrics
        graphics.drawString(text, (width - metrics.stringWidth(text)) / 2, height - JBUI.scale(12))
    }

    private companion object {
        const val DROID_HEIGHT = 74
        const val FLOOR_Y = 92

        val SELECTED_BORDER = JBColor(0x1E9E57, 0x3DDC84)
        val IDLE_BACKGROUND = JBColor(0xFFFFFF, 0x393B40)
        val ACTIVE_BACKGROUND = JBColor(0xEAF8F0, 0x26382E)
    }
}
