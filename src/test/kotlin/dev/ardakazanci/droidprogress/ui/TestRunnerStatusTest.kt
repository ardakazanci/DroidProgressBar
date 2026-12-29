package dev.ardakazanci.droidprogress.ui

import com.intellij.execution.testframework.ui.TestStatusLine
import com.intellij.openapi.progress.util.ColorProgressBar
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.awt.Color
import java.awt.image.BufferedImage
import javax.swing.JProgressBar

/** Uses the IDE's real test status line, so a change in how it reports the result is noticed. */
class TestRunnerStatusTest : BasePlatformTestCase() {
    fun `test the fill turns from green to red when a test fails`() {
        val statusLine = StatusLine()
        val progressBar = statusLine.progressBar
        progressBar.ui = DroidProgressBarUi { DroidStyle.DEFAULT }
        progressBar.setSize(220, 28)
        statusLine.setFraction(1.0)

        statusLine.setStatusColor(ColorProgressBar.GREEN)
        val passed = progressBar.fillColor()
        statusLine.setStatusColor(ColorProgressBar.RED)
        val failed = progressBar.fillColor()

        assertTrue("Expected green but was $passed", passed.green > passed.red && passed.green > passed.blue)
        assertTrue("Expected red but was $failed", failed.red > failed.green && failed.red > failed.blue)
    }

    private class StatusLine : TestStatusLine() {
        val progressBar: JProgressBar get() = myProgressBar
    }

    private fun JProgressBar.fillColor(): Color {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            paint(graphics)
        } finally {
            graphics.dispose()
        }
        return Color(image.getRGB(width / 2, height - 3))
    }
}
