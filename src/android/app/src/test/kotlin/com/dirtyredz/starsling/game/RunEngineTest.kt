package com.dirtyredz.starsling.game

import org.junit.Assert.*
import org.junit.Test

class RunEngineTest {
    @Test fun clearingALevelStartsAFasterOne() {
        val run = RunEngine()
        var tick = 0L
        while (run.score < 65 && tick < 20_000) {
            run.frame(tick++ * 16_666_667)
            if (run.stage == Stage.Aim && kotlin.math.abs(run.angle) < 1) {
                run.fire(run.angle)
                run.fire(32.0)
            }
        }
        assertEquals(65, run.score)
        assertEquals(3, run.level)
        assertEquals(5, run.balloon)
    }

    @Test fun missAndRetry() {
        val run = RunEngine()
        run.frame(0)
        run.fire(run.angle)
        run.frame(200_000_000)
        assertEquals(Stage.Miss, run.stage)
        assertEquals(0, run.score)
        assertEquals(Stage.Aim, RunEngine().stage)
    }

    @Test fun pauseAndDifferentFrameRates() {
        val a = RunEngine()
        val b = RunEngine()
        a.frame(0)
        a.frame(2_000_000_000)
        for (i in 0L..200L) b.frame(i * 10_000_000)
        b.pause()
        b.frame(99_000_000_000)
        assertEquals(16.0, a.angle, 1e-8)
        assertEquals(a.angle, b.angle, 1e-8)
        b.fire(9.0)
        b.frame(99_180_000_000)
        assertEquals(2180L, b.durationMs)
        assertEquals(1, b.score)
        assertEquals(8.8, b.angle, 1e-8)
    }

    @Test fun balloonsShrinkAndSpeedStepsByLevel() {
        assertEquals(listOf(40, 52, 64), (1..3).map(Difficulty::speed))
        assertEquals(9.0, Difficulty.halfWindow(0), 1e-9)
        assertEquals(5.0, Difficulty.halfWindow(29), 1e-9)
        for (i in 0 until Difficulty.count) {
            if (i > 0) assertTrue(Difficulty.radius(i) < Difficulty.radius(i - 1))
            val half = Difficulty.halfWindow(i)
            val drawn = kotlin.math.asin((Difficulty.radius(i) / Difficulty.distance).toDouble())
            assertEquals(half, Math.toDegrees(drawn), 1e-5)
            for (sign in listOf(-1, 1)) {
                assertTrue(Difficulty.hits(sign * half, i))
                assertFalse(Difficulty.hits(sign * (half + .001), i))
            }
        }
    }

    /** Screen sizes from the mockups. The lane runs from the top balloon down to the sling. */
    @Test fun laneFitsPhoneBoardAndLandscape() {
        for ((w, h) in listOf(412 to 915, 1080 to 1920, 1920 to 1080)) {
            val lane = PlayfieldGeometry(w.toFloat(), h.toFloat())
            val top = -Difficulty.distance - 3 * 114f - Difficulty.radius(3)
            assertTrue(lane.pivotY + top * lane.scale >= 0f)
            assertTrue(lane.pivotY + 62f * lane.scale <= h)
            assertTrue(lane.pivotX - 190f * lane.scale >= 0f)
            assertTrue(lane.pivotX + 190f * lane.scale <= w)
        }
    }
}
