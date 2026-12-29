package dev.ardakazanci.droidprogress.ui

import com.intellij.ide.ui.laf.darcula.ui.DarculaProgressBarUI
import com.intellij.openapi.progress.util.ColorProgressBar
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.awt.ComponentOrientation
import java.awt.image.BufferedImage
import javax.swing.JProgressBar
import javax.swing.SwingConstants
import javax.swing.UIManager
import javax.swing.plaf.ProgressBarUI

/** Compares the bars that the Droid leaves alone with what the IDE paints when the plugin is not installed. */
class IdeStyleFallbackTest : BasePlatformTestCase() {
    private var previousStyle: Any? = null

    override fun setUp() {
        super.setUp()
        previousStyle = UIManager.getLookAndFeelDefaults()[PROGRESS_BAR_UI_KEY]
        UIManager.getLookAndFeelDefaults()[PROGRESS_BAR_UI_KEY] = DarculaProgressBarUI::class.java.name
    }

    override fun tearDown() {
        try {
            UIManager.getLookAndFeelDefaults()[PROGRESS_BAR_UI_KEY] = previousStyle
        } catch (e: Throwable) {
            addSuppressedException(e)
        } finally {
            super.tearDown()
        }
    }

    fun `test vertical bars look the same as without the plugin`() {
        assertSameAsIde(width = 28, height = 140) { orientation = SwingConstants.VERTICAL }
    }

    fun `test right-to-left bars look the same as without the plugin`() {
        assertSameAsIde(width = 220, height = 28) { componentOrientation = ComponentOrientation.RIGHT_TO_LEFT }
    }

    fun `test thin bars look the same as without the plugin`() {
        for (height in 1..15) assertSameAsIde(width = 220, height = height, comparePreferredSize = false)
    }

    fun `test all bars look the same as without the plugin while the Droid is off`() {
        assertSameAsIde(width = 220, height = 28, style = null)
        assertSameAsIde(width = 220, height = 4, style = null)
        assertSameAsIde(width = 28, height = 140, style = null) { orientation = SwingConstants.VERTICAL }
        assertSameAsIde(width = 220, height = 28, style = null) {
            isStringPainted = true
            string = "Building"
        }
    }

    fun `test turning the Droid off and on changes an existing bar`() {
        var style: DroidStyle? = DroidStyle.WALKER
        val bar = bar(DroidProgressBarUi { style }, width = 220, height = 28)
        assertTrue(bar.showsDroid())

        style = null
        assertFalse(bar.showsDroid())

        style = DroidStyle.WALKER
        assertTrue(bar.showsDroid())
        assertEquals(28, bar.preferredSize.height)
        assertEquals(40, bar.value)
    }

    fun `test status colors are kept in the IDE style`() {
        for (status in listOf(ColorProgressBar.GREEN, ColorProgressBar.RED, ColorProgressBar.YELLOW)) {
            assertSameAsIde(width = 220, height = 4, comparePreferredSize = false) { foreground = status }
        }
    }

    fun `test the Droid needs 16 pixels and comes back when there is room`() {
        val bar = bar(DroidProgressBarUi { DroidStyle.WALKER }, width = 220, height = 16)
        assertTrue(bar.showsDroid())

        bar.setSize(220, 15)
        assertFalse(bar.showsDroid())
        assertEquals("A thin bar still asks for the Droid's height", 28, bar.preferredSize.height)

        bar.setSize(220, 28)
        assertTrue(bar.showsDroid())
        assertFalse(bar.isOpaque)
    }

    fun `test changing the orientation switches the style both ways`() {
        val bar = bar(DroidProgressBarUi { DroidStyle.WALKER }, width = 60, height = 60)
        assertTrue(bar.showsDroid())

        bar.orientation = SwingConstants.VERTICAL
        assertFalse(bar.showsDroid())

        bar.orientation = SwingConstants.HORIZONTAL
        assertTrue(bar.showsDroid())
    }

    fun `test switching styles leaves no listeners behind`() {
        val bar = bar(DroidProgressBarUi { DroidStyle.WALKER }, width = 220, height = 28).apply { isIndeterminate = true }
        fun listeners() = listOf(bar.changeListeners, bar.propertyChangeListeners, bar.hierarchyListeners).map { it.size }
        bar.paintToImage()
        val before = listeners()

        repeat(3) {
            bar.setSize(220, 4)
            bar.paintToImage()
            bar.setSize(220, 28)
            bar.paintToImage()
        }

        assertEquals(before, listeners())
    }

    private fun assertSameAsIde(
        width: Int,
        height: Int,
        comparePreferredSize: Boolean = true,
        style: DroidStyle? = DroidStyle.WALKER,
        configure: JProgressBar.() -> Unit = {},
    ) {
        val expected = bar(DarculaProgressBarUI(), width, height, configure)
        val actual = bar(DroidProgressBarUi { style }, width, height, configure)

        val expectedPixels = expected.paintToImage().pixels()
        assertTrue("The IDE painted nothing", expectedPixels.any { it != 0 })
        assertEquals("Different at $width x $height", expectedPixels, actual.paintToImage().pixels())
        if (comparePreferredSize) assertEquals(expected.preferredSize, actual.preferredSize)
    }

    private fun bar(
        style: ProgressBarUI,
        width: Int,
        height: Int,
        configure: JProgressBar.() -> Unit = {},
    ) = JProgressBar(0, 100).apply {
        ui = style
        isOpaque = false
        value = 40
        configure()
        setSize(width, height)
    }

    private fun JProgressBar.showsDroid(): Boolean = paintToImage().pixels().any { it and 0xFFFFFF == 0x3DDC84 }

    private fun JProgressBar.paintToImage(): BufferedImage {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            paint(graphics)
        } finally {
            graphics.dispose()
        }
        return image
    }

    private fun BufferedImage.pixels(): List<Int> = getRGB(0, 0, width, height, null, 0, width).toList()
}
