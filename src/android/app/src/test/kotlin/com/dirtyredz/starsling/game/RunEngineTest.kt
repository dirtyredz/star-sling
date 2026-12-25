package com.dirtyredz.starsling.game

import kotlin.math.*
import org.junit.Assert.*
import org.junit.Test

class RunEngineTest {
    @Test fun oneLaunchPiercesInOrderEvenAcrossSkippedFrames() {
        val run = RunEngine()
        run.frame(0)
        run.frame(400_000_000)
        assertEquals(0.0, run.angle, 1e-7)
        run.fire(run.angle)
        run.fire(32.0)
        run.frame(500_000_000)
        assertEquals(0, run.score)
        run.frame(520_000_000)
        assertEquals(1, run.score)
        run.frame(2_000_000_000)
        assertTrue(run.score in 2..29)
        run.pause()
        run.frame(12_000_000_000)
        assertEquals(2000L, run.durationMs)
        run.frame(14_400_000_000)
        run.fire(-32.0)
        assertEquals(0.0, run.angle, 1e-7)
        assertEquals(30, run.score)
        assertEquals(Stage.Finished, run.stage)
        assertEquals(4400L, run.durationMs)
        assertEquals(Stage.Aim, RunEngine().stage)
    }

    @Test fun steadySweepAndDisplayedAngleLock() {
        val run = RunEngine()
        run.frame(0)
        run.frame(350_000_000)
        assertEquals(-4.0, run.angle, 1e-9)
        run.frame(900_000_000)
        val drawn = run.angle
        run.frame(1_050_000_000)
        assertEquals(12.0, run.angle, 1e-9)
        run.fire(drawn)
        run.frame(5_600_000_000)
        assertEquals(24.0, run.angle, 1e-9)
        assertEquals(0, run.score)
        assertEquals(Stage.Finished, run.stage)
    }

    @Test fun missAndSingleHitEndOnlyOnceTheArrowLeaves() {
        val miss = RunEngine()
        miss.frame(0)
        miss.fire(miss.angle)
        miss.frame(100_000_000)
        assertEquals(Stage.Flight, miss.stage)
        miss.frame(500_000_000)
        assertEquals(Stage.Finished, miss.stage)
        val hit = RunEngine()
        hit.frame(0)
        hit.fire(8.0)
        hit.frame(120_000_000)
        assertEquals(Stage.Flight, hit.stage)
        hit.frame(131_000_000)
        assertEquals(1, hit.score)
        assertEquals(Stage.Flight, hit.stage)
        hit.frame(1_000_000_000)
        assertEquals(1, hit.score)
        assertEquals(Stage.Finished, hit.stage)
    }

    @Test fun cameraHoldsAtTheLastHitWhileTheArrowAccelerates() {
        val run = RunEngine()
        run.frame(0)
        run.fire(8.0)
        run.frame(200_000_000)
        val camera = run.cameraTip
        val first = run.tip
        run.frame(250_000_000)
        val second = run.tip
        run.frame(300_000_000)
        assertEquals(camera, run.cameraTip, 0f)
        assertTrue(run.tip - second > second - first)
    }

    @Test fun everyGapIsHalfTheOriginal() {
        for (i in 1 until Difficulty.count) {
            val radii = Difficulty.radius(i) + Difficulty.radius(i - 1)
            val gap = Difficulty.distance(i) - Difficulty.distance(i - 1) - radii
            assertTrue(gap > 0)
            assertEquals((112f - radii) / 2, gap, .001f)
        }
    }

    @Test fun bothEdgesOfEveryDrawnCircle() {
        repeat(Difficulty.count) { i ->
            if (i > 0) assertTrue(Difficulty.radius(i) < Difficulty.radius(i - 1))
            val half = Math.toDegrees(asin(Difficulty.radius(i).toDouble() / Difficulty.distance(i)))
            for (sign in listOf(-1, 1)) {
                for (delta in listOf(-.0001, .0001)) {
                    val run = RunEngine()
                    run.frame(0)
                    run.fire(sign * (half + delta))
                    run.frame(3_600_000_000)
                    assertEquals(if (delta < 0) i + 1 else i, run.score)
                }
            }
        }
    }

    @Test fun popsStayVisibleAndTheArrowLeavesPhonesAndBoards() {
        for ((w, h) in listOf(360f to 620f, 1080f to 1600f, 980f to 720f, 380f to 300f)) {
            for (angle in listOf(0.0, -0.48, 1.88, -32.0)) {
                val run = RunEngine()
                val view = PlayfieldGeometry.View(w, h, 20f, 60f)
                run.viewport(w, h, view.marginX, view.marginY)
                run.fire(angle)
                for (ms in 0..3600 step 16) {
                    val before = run.score
                    run.frame(ms * 1_000_000L)
                    val lane = PlayfieldGeometry(view, run)
                    if (run.tip == run.cameraTip) {
                        val tip = run.tip * lane.scale
                        assertTrue(lane.pivotX + tip * sin(Math.toRadians(angle)) in 0.0..w.toDouble())
                        assertTrue(lane.pivotY - tip * cos(Math.toRadians(angle)) in 0.0..h.toDouble())
                    }
                    for (i in before until run.score) {
                        val r = Difficulty.radius(i) * lane.scale
                        assertTrue(lane.pivotX in r..(w - r))
                        assertTrue(lane.pivotY - Difficulty.distance(i) * lane.scale in r..(h - r))
                    }
                }
                assertEquals(Stage.Finished, run.stage)
                assertTrue(PlayfieldGeometry(view, run).cleared(run.tip, run.angle))
            }
        }
    }
}
