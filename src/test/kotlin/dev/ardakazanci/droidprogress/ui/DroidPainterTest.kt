package dev.ardakazanci.droidprogress.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.image.BufferedImage
import kotlin.math.ceil

class DroidPainterTest {
    @Test
    fun `every move draws a green robot with eyes`() {
        for (move in DroidMove.entries) {
            val pixels = render(move, move.restPhase).opaquePixels().map { (_, _, rgb) -> rgb and 0xFFFFFF }.toSet()
            assertTrue("$move has no green body", 0x3DDC84 in pixels)
            assertTrue("$move has no white eyes", 0xFFFFFF in pixels)
        }
    }

    @Test
    fun `no pose leaves its canvas`() {
        for (move in DroidMove.entries) {
            val width = ceil(move.canvasWidth * HEIGHT / move.canvasHeight).toInt()
            for (frame in 0 until FRAMES) {
                val outside = render(move, frame.toDouble() / FRAMES).opaquePixels().any { (x, y, _) ->
                    x < MARGIN || y < MARGIN || x >= MARGIN + width || y >= MARGIN + HEIGHT
                }
                assertFalse("$move is clipped at frame $frame", outside)
            }
        }
    }

    @Test
    fun `every move is animated and loops without a jump`() {
        for (move in DroidMove.entries) {
            val frames = (0 until FRAMES).map { render(move, it.toDouble() / FRAMES).pixels().toList() }
            assertTrue("$move barely moves", frames.toSet().size > FRAMES / 2)

            val changes = frames.indices.map { index -> difference(frames[index], frames[(index + 1) % FRAMES]) }
            assertTrue("$move jumps when it loops", changes.last() <= changes.dropLast(1).max() * 1.25)
        }
    }

    @Test
    fun `phase stays within one loop`() {
        for (millis in listOf(-1L, 0L, 1L, DroidAnimation.LOOP_MILLIS - 1, DroidAnimation.LOOP_MILLIS)) {
            assertTrue(DroidAnimation.phaseAt(millis) in 0.0..<1.0)
        }
    }

    private fun render(move: DroidMove, phase: Double): BufferedImage {
        val width = ceil(move.canvasWidth * HEIGHT / move.canvasHeight).toInt()
        val image = BufferedImage(width + 2 * MARGIN, HEIGHT + 2 * MARGIN, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            DroidPainter.paint(graphics, move, phase, MARGIN.toDouble(), MARGIN.toDouble(), HEIGHT.toDouble())
        } finally {
            graphics.dispose()
        }
        return image
    }

    private fun BufferedImage.pixels(): IntArray = getRGB(0, 0, width, height, null, 0, width)

    private fun BufferedImage.opaquePixels(): List<Triple<Int, Int, Int>> =
        pixels().withIndex().filter { it.value ushr 24 > 128 }.map { Triple(it.index % width, it.index / width, it.value) }

    private fun difference(first: List<Int>, second: List<Int>): Int = first.indices.count { first[it] != second[it] }

    private companion object {
        const val HEIGHT = 96
        const val MARGIN = 24
        const val FRAMES = 32
    }
}
