package dev.ardakazanci.droidprogress.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
