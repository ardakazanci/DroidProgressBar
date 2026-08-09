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
        val safeFraction = if (fraction.isFinite()) fraction.coerceIn(0.0, 1.0) else 0.0
        return trackX + (travel * safeFraction).roundToInt()
    }

    fun centeredX(trackX: Int, trackWidth: Int, iconWidth: Int): Int =
        trackX + availableTravel(trackWidth, iconWidth) / 2

    fun centeredY(trackY: Int, trackHeight: Int, iconHeight: Int): Int {
        val availableHeight = (trackHeight - iconHeight).coerceAtLeast(0)
        return trackY + availableHeight / 2
    }

    private fun availableTravel(trackWidth: Int, iconWidth: Int): Int =
        (trackWidth - iconWidth).coerceAtLeast(0)
}
