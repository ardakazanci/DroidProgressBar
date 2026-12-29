package dev.ardakazanci.droidprogress.ui

import kotlin.math.roundToInt

internal object ProgressBarGeometry {
    fun determinateX(
        trackX: Int,
        trackWidth: Int,
        iconWidth: Int,
        fraction: Double,
    ): Int {
        val travel = availableTravel(trackWidth, iconWidth)
        return trackX + (travel * safeFraction(fraction)).roundToInt()
    }

    /** The end of the fill is always under the icon placed by [determinateX] for the same fraction. */
    fun fillWidth(trackWidth: Int, fraction: Double): Double = trackWidth * safeFraction(fraction)

    fun centeredX(trackX: Int, trackWidth: Int, iconWidth: Int): Int =
        trackX + availableTravel(trackWidth, iconWidth) / 2

    fun centeredY(trackY: Int, trackHeight: Int, iconHeight: Int): Int {
        val availableHeight = (trackHeight - iconHeight).coerceAtLeast(0)
        return trackY + availableHeight / 2
    }

    private fun safeFraction(fraction: Double): Double =
        if (fraction.isFinite()) fraction.coerceIn(0.0, 1.0) else 0.0

    private fun availableTravel(trackWidth: Int, iconWidth: Int): Int =
        (trackWidth - iconWidth).coerceAtLeast(0)
}
