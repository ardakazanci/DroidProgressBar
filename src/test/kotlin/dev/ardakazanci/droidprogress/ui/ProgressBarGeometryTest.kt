package dev.ardakazanci.droidprogress.ui

import org.junit.Assert.assertEquals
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
