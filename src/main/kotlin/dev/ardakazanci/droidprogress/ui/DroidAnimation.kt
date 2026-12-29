package dev.ardakazanci.droidprogress.ui

import javax.swing.JComponent
import javax.swing.Timer

/**
 * Keeps a component animating for as long as it is being painted.
 *
 * Every paint requests a single follow-up frame, so hidden and removed components stop on their own.
 */
internal class DroidAnimation(private val component: JComponent) {
    private val nextFrame = Timer(FRAME_MILLIS) { component.repaint() }.apply { isRepeats = false }

    fun requestNextFrame() {
        if (component.isShowing && !nextFrame.isRunning) nextFrame.start()
    }

    fun stop() = nextFrame.stop()

    companion object {
        const val FRAME_MILLIS = 50
        const val LOOP_MILLIS = 1_280L

        fun currentPhase(): Double = phaseAt(System.nanoTime() / 1_000_000)

        fun phaseAt(millis: Long): Double = Math.floorMod(millis, LOOP_MILLIS).toDouble() / LOOP_MILLIS
    }
}
