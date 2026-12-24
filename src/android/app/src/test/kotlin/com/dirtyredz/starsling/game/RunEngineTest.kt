package com.dirtyredz.starsling.game

import org.junit.Assert.*
import org.junit.Test

class RunEngineTest {
    @Test fun fullRunAtDisplayedAngles() {
        val run = RunEngine()
        for (tick in 0L..6000L) {
            run.frame(tick * 16_666_667)
            if (run.stage == Stage.Aim && kotlin.math.abs(run.angle) < 1) {
                run.fire(run.angle)
                run.fire(32.0)
            }
        }
        assertEquals(Stage.Won, run.stage)
        assertEquals(30, run.score)
        run.fire(0.0)
        assertEquals(Stage.Won, run.stage)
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
        assertEquals(24.0, a.angle, 1e-8)
        assertEquals(a.angle, b.angle, 1e-8)
        b.fire(9.0)
        b.frame(99_180_000_000)
        assertEquals(1, b.score)
        assertEquals(17.52, b.angle, 1e-8)
    }

    @Test fun curveAndGeometry() {
        listOf(36, 45, 56, 68, 84, 100).forEachIndexed { band, speed ->
            repeat(5) { assertEquals(speed, Difficulty.speed(band * 5 + it)) }
        }
        for ((w, h) in listOf(412 to 915, 1080 to 1920, 1920 to 1080)) {
            val scale = PlayfieldGeometry(w.toFloat(), h.toFloat()).scale
            val ratio = Difficulty.radius * scale / (Difficulty.distance * scale)
            assertEquals(9.0, Math.toDegrees(kotlin.math.asin(ratio.toDouble())), 1e-5)
            for (sign in listOf(-1, 1)) {
                assertTrue(Difficulty.hits(sign * 9.0))
                assertFalse(Difficulty.hits(sign * 9.001))
            }
        }
    }
}
