package dev.ardakazanci.droidprogress.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressBarGeometryTest {
    @Test
    fun `determinate position follows the available track`() {
        assertEquals(4, ProgressBarGeometry.determinateX(4, 100, 20, 0.0))
        assertEquals(44, ProgressBarGeometry.determinateX(4, 100, 20, 0.5))
        assertEquals(84, ProgressBarGeometry.determinateX(4, 100, 20, 1.0))
    }

    @Test
    fun `determinate fraction is clamped`() {
        assertEquals(4, ProgressBarGeometry.determinateX(4, 100, 20, -1.0))
        assertEquals(84, ProgressBarGeometry.determinateX(4, 100, 20, 2.0))
    }

    @Test
    fun `fill matches the fraction and ends under the icon`() {
        assertEquals(0.0, ProgressBarGeometry.fillWidth(100, 0.0), 0.0)
        assertEquals(50.0, ProgressBarGeometry.fillWidth(100, 0.5), 0.0)
        assertEquals(100.0, ProgressBarGeometry.fillWidth(100, 1.0), 0.0)

        for (percent in 0..100) {
            val iconX = ProgressBarGeometry.determinateX(0, 100, 20, percent / 100.0)
            val fillEnd = ProgressBarGeometry.fillWidth(100, percent / 100.0)
            assertTrue("The fill leaves the icon at $percent%", fillEnd >= iconX - 1 && fillEnd <= iconX + 21)
        }
    }

    @Test
    fun `fill is clamped and ignores an unknown fraction`() {
        assertEquals(0.0, ProgressBarGeometry.fillWidth(100, -1.0), 0.0)
        assertEquals(100.0, ProgressBarGeometry.fillWidth(100, 2.0), 0.0)
        assertEquals(0.0, ProgressBarGeometry.fillWidth(100, Double.NaN), 0.0)
    }

    @Test
    fun `an icon wider than the track stays at its origin`() {
        assertEquals(6, ProgressBarGeometry.determinateX(6, 12, 20, 1.0))
        assertEquals(6, ProgressBarGeometry.centeredX(6, 12, 20))
    }

    @Test
    fun `icon is centered within the track`() {
        assertEquals(44, ProgressBarGeometry.centeredX(4, 100, 20))
        assertEquals(4, ProgressBarGeometry.centeredY(2, 24, 20))
    }

    @Test
    fun `oversized icon never moves before the track origin`() {
        assertEquals(6, ProgressBarGeometry.centeredX(6, 12, 20))
        assertEquals(2, ProgressBarGeometry.centeredY(2, 12, 20))
    }
}
