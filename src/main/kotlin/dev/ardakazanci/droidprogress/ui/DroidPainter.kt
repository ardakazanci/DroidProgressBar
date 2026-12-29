package dev.ardakazanci.droidprogress.ui

import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.Shape
import java.awt.geom.AffineTransform
import java.awt.geom.Arc2D
import java.awt.geom.Area
import java.awt.geom.Ellipse2D
import java.awt.geom.Rectangle2D
import java.awt.geom.RoundRectangle2D
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws the Android robot as vectors, so it stays sharp at every size and display scale.
 *
 * The robot's origin is the center of the neck: the head is above it and the body is below it.
 */
internal object DroidPainter {
    private const val TAU = 2 * PI
    private const val EYE_RADIUS = 11.5
    private const val CLOSED_EYE_RADIUS = 2.6
    private const val FEET_Y = 200.0

    private val DROID_GREEN = Color(0x3DDC84)

    private val HEAD: Shape = Arc2D.Double(-92.0, -83.0, 184.0, 166.0, 0.0, 180.0, Arc2D.CHORD)
    private val ANTENNA: Shape = capsule(length = 43.4, radius = 7.0)
    private val ARM: Shape = capsule(length = 74.0, radius = 20.0)
    private val LEG: Shape = capsule(length = 60.0, radius = 21.0)
    private val BODY: Shape = Area(RoundRectangle2D.Double(-92.0, -60.0, 184.0, 212.0, 52.0, 52.0)).apply {
        intersect(Area(Rectangle2D.Double(-92.0, 11.0, 184.0, 141.0)))
    }

    /** Paints [move] at [phase], where one loop runs from 0 to 1, scaled to [height] with its top left at [x], [y]. */
    fun paint(graphics: Graphics, move: DroidMove, phase: Double, x: Double, y: Double, height: Double) {
        val copy = graphics.create() as? Graphics2D ?: return
        try {
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            copy.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
            copy.translate(x, y)
            val scale = height / move.canvasHeight
            copy.scale(scale, scale)
            when (move) {
                DroidMove.WALK -> copy.walk(phase)
                DroidMove.WAVE -> copy.wave(phase)
                DroidMove.DANCE -> copy.dance(phase)
                DroidMove.HOP -> copy.hop(phase)
            }
        } finally {
            copy.dispose()
        }
    }

    private fun Graphics2D.walk(phase: Double) {
        val swing = sin(TAU * 2 * phase)
        val ground = moved(200.0, 130.0)
        val torso = moved(200.0, 130.0 - 9 * abs(cos(TAU * 2 * phase))) * turned(5 * swing, pivotY = 190.0)

        steppingLegs(ground, swing, stepHeight = 30.0)
        fill(torso, BODY)
        arm(torso, side = -1, degrees = 14 + 30 * max(0.0, swing))
        arm(torso, side = 1, degrees = 14 + 30 * max(0.0, -swing))
        head(
            torso * moved(0.0, -4 * abs(swing)) * turned(-3 * swing),
            antennaDegrees = -9 * sin(TAU * 2 * phase - 0.9),
            blink = pulse(phase, center = 0.62, width = 0.06),
            gaze = 3.0,
        )
    }

    private fun Graphics2D.wave(phase: Double) {
        val hop = 16 * pulse(phase, center = 0.86, width = 0.10)
        val squash = pulse(phase, center = 0.74, width = 0.05) + pulse(phase, center = 0.98, width = 0.05)
        val raised = when {
            phase < 0.12 -> smooth(phase / 0.12)
            phase < 0.60 -> 1.0
            else -> smooth(1 - (phase - 0.60) / 0.12)
        }
        val base = moved(200.0, 140.0 - hop) * scaled(1 + 0.05 * squash, 1 - 0.07 * squash, pivotY = FEET_Y)
        val torso = base * turned(-3.5 * raised, pivotY = 190.0)

        leg(base, side = -1)
        leg(base, side = 1)
        fill(torso, BODY)
        arm(torso, side = -1, degrees = 4 + 2.2 * hop)
        arm(torso, side = 1, degrees = 4 + 2.2 * hop + raised * (140 + 24 * sin(TAU * 4.5 * phase)))
        head(
            torso * moved(0.0, -6 * raised) * turned(5 * raised),
            antennaDegrees = 6 * raised * sin(TAU * 4 * phase),
            blink = pulse(phase, center = 0.80, width = 0.05),
            wink = pulse(phase, center = 0.36, width = 0.09),
        )
    }

    private fun Graphics2D.dance(phase: Double) {
        val sway = sin(TAU * 2 * phase)
        val dip = 1 - abs(sway)
        val nod = sin(TAU * 2 * phase - 0.5)
        val ground = moved(245.0, 146.0)
        val torso = moved(245.0 + 13 * sway, 146.0) *
            turned(6 * sway, pivotY = 190.0) *
            scaled(1 + 0.03 * dip, 1 - 0.05 * dip, pivotY = FEET_Y)

        steppingLegs(ground, sway, stepHeight = 24.0)
        fill(torso, BODY)
        arm(torso, side = -1, degrees = 18 + 130 * smooth((1 - sway) / 2))
        arm(torso, side = 1, degrees = 18 + 130 * smooth((1 + sway) / 2))
        head(
            torso * moved(0.0, -7 * abs(nod)) * turned(5 * nod),
            antennaDegrees = -13 * sin(TAU * 2 * phase - 1.1),
            blink = pulse(phase, center = 0.50, width = 0.06),
            gaze = 5 * sway,
        )
    }

    private fun Graphics2D.hop(phase: Double) {
        val jump = (2 * phase) % 1.0
        val airborne = jump < HOP_AIR_TIME
        val flight = if (airborne) jump / HOP_AIR_TIME else 1.0
        val lift = 4 * flight * (1 - flight)
        val velocity = if (airborne) 1 - 2 * flight else 0.0
        val stretch = if (airborne) 0.10 * abs(velocity) else 0.0
        val squash = if (airborne) 0.0 else 0.24 * sin(PI * (jump - HOP_AIR_TIME) / (1 - HOP_AIR_TIME))
        val tilt = (if (phase < 0.5) 8 else -8) * lift

        head(
            moved(131.0, 186.0 - 52 * lift) *
                turned(tilt, pivotY = -40.0) *
                scaled(1 + 0.75 * squash - 0.6 * stretch, 1 - squash + stretch),
            antennaDegrees = 0.0,
            antennaSpread = 40 * squash - 16 * velocity,
            blink = pulse(phase, center = 0.81, width = 0.07),
        )
    }

    private fun Graphics2D.head(
        at: AffineTransform,
        antennaDegrees: Double,
        antennaSpread: Double = 0.0,
        blink: Double = 0.0,
        wink: Double = 0.0,
        gaze: Double = 0.0,
    ) {
        for (side in SIDES) {
            // Antennas lean outwards by 29 degrees; capsules point down, so turn them upwards first.
            val lean = 180 + side * 29 + antennaDegrees + side * antennaSpread
            fill(at * moved(side * 42.0, -60.0) * turned(lean), ANTENNA)
        }
        fill(at, HEAD)
        for (side in SIDES) {
            val closed = if (side > 0) max(blink, wink) else blink
            val radiusX = EYE_RADIUS * (1 + 0.25 * closed)
            val radiusY = max(EYE_RADIUS * (1 - closed), CLOSED_EYE_RADIUS)
            val eye = Ellipse2D.Double(side * 42 + gaze - radiusX, -38 - radiusY, 2 * radiusX, 2 * radiusY)
            fill(at, eye, Color.WHITE)
        }
    }

    /** Swings an arm outwards from the shoulder: 0 hangs down and 180 points up. */
    private fun Graphics2D.arm(at: AffineTransform, side: Int, degrees: Double) {
        fill(at * moved(side * 124.0, 32.0) * turned(-side * degrees), ARM)
    }

    private fun Graphics2D.leg(at: AffineTransform, side: Int, lift: Double = 0.0) {
        fill(at * moved(side * 39.0, 120.0 - lift), LEG)
    }

    private fun Graphics2D.steppingLegs(at: AffineTransform, swing: Double, stepHeight: Double) {
        leg(at, side = -1, lift = stepHeight * max(0.0, swing))
        leg(at, side = 1, lift = stepHeight * max(0.0, -swing))
    }

    private fun Graphics2D.fill(at: AffineTransform, shape: Shape, color: Color = DROID_GREEN) {
        this.color = color
        fill(at.createTransformedShape(shape))
    }

    /** A rounded bar that starts at the origin and points down. */
    private fun capsule(length: Double, radius: Double): Shape =
        RoundRectangle2D.Double(-radius, -radius, 2 * radius, length + 2 * radius, 2 * radius, 2 * radius)

    private fun smooth(value: Double): Double {
        val clamped = value.coerceIn(0.0, 1.0)
        return clamped * clamped * (3 - 2 * clamped)
    }

    /** Rises to 1 at [center] and falls back to 0 within [width] on both sides, wrapping around the loop. */
    private fun pulse(phase: Double, center: Double, width: Double): Double {
        val distance = abs(phase - center)
        return smooth(1 - min(distance, 1 - distance) / width)
    }

    private fun moved(x: Double, y: Double) = AffineTransform.getTranslateInstance(x, y)

    private fun turned(degrees: Double, pivotY: Double = 0.0) =
        AffineTransform.getRotateInstance(Math.toRadians(degrees), 0.0, pivotY)

    private fun scaled(x: Double, y: Double, pivotY: Double = 0.0) =
        moved(0.0, pivotY) * AffineTransform.getScaleInstance(x, y) * moved(0.0, -pivotY)

    private operator fun AffineTransform.times(next: AffineTransform) =
        AffineTransform(this).apply { concatenate(next) }

    private const val HOP_AIR_TIME = 0.62
    private val SIDES = intArrayOf(-1, 1)
}
