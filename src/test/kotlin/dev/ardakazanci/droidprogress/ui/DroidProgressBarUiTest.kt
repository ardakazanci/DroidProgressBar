package dev.ardakazanci.droidprogress.ui

import com.intellij.openapi.progress.util.ColorProgressBar
import com.intellij.ui.JBColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Color
import java.awt.ComponentOrientation
import java.awt.image.BufferedImage
import javax.swing.JProgressBar
import javax.swing.SwingConstants
import javax.swing.SwingUtilities

class DroidProgressBarUiTest {
    @Test
    fun `factory creates the custom delegate`() = onEdt {
        assertTrue(DroidProgressBarUiFactory.createUI(JProgressBar()) is DroidProgressBarUi)
    }

    @Test
    fun `determinate painting preserves progress state and text`() = onEdt {
        val progressBar = progressBar().apply {
            value = 50
            string = "Syncing"
            isStringPainted = true
        }

        paint(progressBar)

        assertEquals(50, progressBar.value)
        assertEquals("Syncing", progressBar.string)
        assertTrue(progressBar.preferredSize.height >= 28)
    }

    @Test
    fun `indeterminate painting can be repeated safely`() = onEdt {
        val progressBar = progressBar().apply {
            isIndeterminate = true
            string = "Indexing"
            isStringPainted = true
        }

        repeat(3) { paint(progressBar) }
        progressBar.isIndeterminate = false

        assertEquals("Indexing", progressBar.string)
    }

    @Test
    fun `supported progress bars leave their track background transparent`() = onEdt {
        val progressBar = JProgressBar(0, 100).apply {
            background = Color.BLACK
            isOpaque = true
            value = 50
            setSize(220, 40)
            ui = DroidProgressBarUi()
        }

        val image = paint(progressBar)

        assertFalse(progressBar.isOpaque)
        assertEquals(0, image.getRGB(4, 4) ushr 24)
    }

    @Test
    fun `unsupported orientations fall back without changing state`() = onEdt {
        val vertical = progressBar(width = 32, height = 140).apply {
            orientation = SwingConstants.VERTICAL
            value = 25
        }
        val rightToLeft = progressBar().apply {
            componentOrientation = ComponentOrientation.RIGHT_TO_LEFT
            value = 75
        }

        paint(vertical)
        paint(rightToLeft)

        assertEquals(25, vertical.value)
        assertEquals(75, rightToLeft.value)
    }

    @Test
    fun `each style paints its own determinate and indeterminate move`() = onEdt {
        var style = DroidStyle.DANCER
        val progressBar = JProgressBar(0, 100).apply {
            setSize(220, 28)
            ui = DroidProgressBarUi { style }
        }

        fun paintedWidth(): Int {
            val image = paint(progressBar)
            return (0 until image.width).count { x -> (0 until image.height).any { y -> image.getRGB(x, y) != 0 } }
        }

        for (candidate in DroidStyle.entries) {
            style = candidate
            for (indeterminate in listOf(false, true)) {
                progressBar.isIndeterminate = indeterminate
                assertTrue("$candidate painted nothing", paintedWidth() > 10)
            }
        }
    }

    @Test
    fun `an indeterminate Droid does not run the Swing animation timer`() = onEdt {
        var repaints = 0
        val progressBar = object : JProgressBar(0, 100) {
            override fun isDisplayable() = true
            override fun repaint(delay: Long, x: Int, y: Int, width: Int, height: Int) {
                repaints++
            }
        }
        progressBar.ui = DroidProgressBarUi()
        progressBar.isIndeterminate = true
        repaints = 0

        val waiting = java.awt.Toolkit.getDefaultToolkit().systemEventQueue.createSecondaryLoop()
        javax.swing.Timer(400) { waiting.exit() }.apply { isRepeats = false }.start()
        waiting.enter()

        assertEquals(0, repaints)
        progressBar.ui = null
    }

    @Test
    fun `determinate fill grows with the value and leaves the rest of the track visible`() = onEdt {
        val progressBar = progressBar(height = 28)

        fun lineColors(value: Int): List<Int> {
            progressBar.value = value
            val image = paint(progressBar)
            return (2 until image.width - 2).map { x -> image.getRGB(x, LINE_CENTER_Y) }
        }

        val empty = lineColors(0)
        val half = lineColors(50)
        val full = lineColors(100)

        assertEquals("An empty bar has a single track color", 1, empty.toSet().size)
        assertEquals("A full bar has a single fill color", 1, full.toSet().size)
        assertNotEquals(empty.first(), full.first())
        assertEquals(full.first(), half.first())
        assertEquals(empty.last(), half.last())
        assertEquals(half.size / 2.0, half.count { it == full.first() }.toDouble(), 2.0)
    }

    @Test
    fun `line colors follow the light and dark themes`() = onEdt {
        val progressBar = progressBar(height = 28).apply { value = 50 }
        val wasDark = !JBColor.isBright()
        try {
            val (light, dark) = listOf(false, true).map { isDark ->
                JBColor.setDark(isDark)
                val image = paint(progressBar)
                image.getRGB(10, LINE_CENTER_Y) to image.getRGB(210, LINE_CENTER_Y)
            }
            assertNotEquals(light.first, dark.first)
            assertNotEquals(light.second, dark.second)
        } finally {
            JBColor.setDark(wasDark)
        }
    }

    @Test
    fun `fill shows the status and leaves the track alone`() = onEdt {
        fun lineColors(status: String? = null, foreground: Color = Color.GRAY): Pair<Int, Int> {
            val progressBar = progressBar(height = 28).apply {
                value = 50
                this.foreground = foreground
                putClientProperty("ProgressBar.status", status)
            }
            val image = paint(progressBar)
            return image.getRGB(10, LINE_CENTER_Y) to image.getRGB(210, LINE_CENTER_Y)
        }

        val normal = lineColors()
        val fromProperty = listOf("passed", "failed", "warning").map { lineColors(status = it) }
        val fromForeground = listOf(ColorProgressBar.GREEN, ColorProgressBar.RED, ColorProgressBar.YELLOW)
            .map { lineColors(foreground = it) }

        assertEquals("Both signals give the same result", fromProperty, fromForeground)
        assertEquals("Every status has its own fill", 4, (fromProperty + normal).map { it.first }.toSet().size)
        assertEquals("The track never changes", setOf(normal.second), fromProperty.map { it.second }.toSet())
        assertEquals("Other foreground colors keep the normal fill", normal, lineColors(foreground = Color.RED))
        assertEquals("An unknown status keeps the normal fill", normal, lineColors(status = "other"))
    }

    @Test
    fun `indeterminate progress has no line`() = onEdt {
        val progressBar = progressBar(height = 28).apply { isIndeterminate = true }

        val image = paint(progressBar)

        assertTrue((0 until 60).all { x -> (0 until image.height).all { y -> image.getRGB(x, y) == 0 } })
    }

    private fun progressBar(width: Int = 220, height: Int = 40): JProgressBar =
        JProgressBar(0, 100).apply {
            setSize(width, height)
            ui = DroidProgressBarUi()
        }

    private fun paint(progressBar: JProgressBar): BufferedImage {
        val image = BufferedImage(progressBar.width, progressBar.height, BufferedImage.TYPE_INT_ARGB)
        image.createGraphics().use { graphics -> progressBar.paint(graphics) }
        return image
    }

    private companion object {
        /** In a 28 px bar, the 24 px Droid and the 3 px line leave the line at 24 to 27. */
        const val LINE_CENTER_Y = 25
    }

    private fun onEdt(block: () -> Unit) {
        if (SwingUtilities.isEventDispatchThread()) {
            block()
        } else {
            SwingUtilities.invokeAndWait(block)
        }
    }
}

private inline fun <T : java.awt.Graphics> T.use(block: (T) -> Unit) {
    try {
        block(this)
    } finally {
        dispose()
    }
}
