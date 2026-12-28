package com.dirtyredz.starsling.gameplay.game

import com.dirtyredz.starsling.gameplay.play.burstOverscan
import kotlin.math.*
import org.junit.Assert.*
import org.junit.Test

class RunEngineTest {
    @Test fun slingTimesFollowAcceptedLaunchPauseAndLevelReset() {
        val run = RunEngine()
        run.frame(0)
        run.fire(0.0, 2)
        run.frame(100_000_000)
        assertEquals(100_000_000L, run.aimElapsedNanos)
        run.fire(0.0, 1)
        run.frame(130_000_000)
        run.fire(32.0, 1)
        run.pause()
        run.frame(2_000_000_000)
        assertEquals(100_000_000L, run.aimElapsedNanos)
        assertEquals(30_000_000L, run.flightElapsedNanos)
        run.frame(7_000_000_000)
        assertEquals(2, run.level)
        assertEquals(30, run.score)
        assertEquals(0L, run.aimElapsedNanos)
        assertEquals(0L, run.flightElapsedNanos)
    }

    @Test fun oneLaunchPiercesInOrderEvenAcrossSkippedFrames() {
        val run = RunEngine()
        run.frame(0)
        run.frame(533_333_333)
        assertEquals(0.0, run.angle, 1e-7)
        run.fire(run.angle, 1)
        run.fire(32.0, 1)
        run.frame(633_333_333)
        assertEquals(0, run.score)
        run.frame(653_333_333)
        assertEquals(1, run.score)
        run.frame(2_000_000_000)
        assertTrue(run.score in 2..29)
        run.pause()
        run.frame(12_000_000_000)
        assertEquals(2000L, run.durationMs)
        run.frame(13_100_000_000)
        assertEquals(30, run.popped)
        assertEquals(Stage.Flight, run.stage)
        assertEquals(1, run.level)
        run.frame(14_400_000_000)
        run.fire(0.0, 1)
        assertEquals(Stage.Aim, run.stage)
        assertEquals(2, run.level)
        assertEquals(-32.0, run.angle, 0.0)
        assertEquals(145f, run.tip, 0f)
        assertEquals(0, run.popped)
        assertTrue(run.travelSinceHit(0) < 0)
        assertEquals(30, run.score)
        assertEquals(4400L, run.durationMs)
        run.pause()
        run.frame(20_000_000_000)
        run.fire(run.angle, 2)
        run.frame(21_000_000_000)
        assertEquals(Stage.Finished, run.stage)
        assertEquals(30, run.score)
        assertEquals(5400L, run.durationMs)
    }

    @Test fun onlyPerfectStacksAdvanceAndTotalsAccumulate() {
        for (clears in 0..2) {
            val run = RunEngine()
            assertEquals(1, run.level)
            assertEquals(0, run.score)
            run.frame(0)
            for (level in 1..(clears + 1)) {
                val start = (level - 1) * 5_000_000_000L
                assertEquals(Stage.Aim, run.stage)
                assertEquals(level, run.level)
                assertEquals(-32.0, run.angle, 0.0)
                run.frame(start + 500_000_000)
                assertEquals(listOf(-2.0, 3.0, 8.0)[level - 1], run.angle, 1e-9)
                val angle = when {
                    level <= clears -> 0.0
                    clears == 0 -> 0.57
                    else -> 1.88
                }
                run.fire(angle, level)
                run.frame(start + 5_000_000_000)
            }
            assertEquals(Stage.Finished, run.stage)
            assertEquals(listOf(29, 40, 70)[clears], run.score)
            assertEquals((clears + 1) * 5000L, run.durationMs)
        }
    }

    @Test fun aChosenStartLevelSetsTheSpeedAndTotal() {
        assertEquals(listOf(1, 1, 2, 2, 3, 334), listOf(0, 29, 30, 59, 60, 9999).map(Difficulty::highestStart))
        val run = RunEngine(2)
        assertEquals(30, run.score)
        run.frame(0)
        run.frame(500_000_000)
        assertEquals(3.0, run.angle, 1e-9)
        run.fire(1.88, 2)
        run.frame(5_000_000_000)
        assertEquals(Stage.Finished, run.stage)
        assertEquals(40, run.score)
        assertEquals(2, run.startLevel)
    }

    @Test fun steadySweepAndDisplayedAngleLock() {
        val run = RunEngine()
        run.frame(0)
        run.frame(350_000_000)
        assertEquals(-11.0, run.angle, 1e-9)
        run.frame(900_000_000)
        val drawn = run.angle
        run.frame(1_200_000_000)
        assertEquals(24.0, run.angle, 1e-9)
        run.fire(drawn, 1)
        run.frame(5_600_000_000)
        assertEquals(22.0, run.angle, 1e-9)
        assertEquals(0, run.score)
        assertEquals(Stage.Finished, run.stage)
    }

    @Test fun missAndSingleHitEndOnlyOnceTheArrowLeaves() {
        val miss = RunEngine()
        miss.frame(0)
        miss.fire(miss.angle, 1)
        miss.frame(100_000_000)
        assertEquals(Stage.Flight, miss.stage)
        miss.frame(500_000_000)
        assertEquals(Stage.Finished, miss.stage)
        val hit = RunEngine()
        hit.frame(0)
        hit.fire(8.0, 1)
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
        run.fire(8.0, 1)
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
                    run.fire(sign * (half + delta), 1)
                    run.frame(3_600_000_000)
                    assertEquals(if (delta < 0) i + 1 else i, run.score)
                }
            }
        }
    }

    @Test fun openingStackExtendsThroughTheHudToTheScreenEdge() {
        // Padded canvas width, height and top inset on phones, landscape and the board.
        for ((w, h, inset) in listOf(
            Triple(1034f, 1769f, 170f), Triple(1038f, 1793f, 158f),
            Triple(1032f, 1749f, 180f), Triple(304f, 448f, 60f),
            Triple(1028f, 1064f, 8f), Triple(1064f, 1584f, 224f)
        )) {
            val lane = PlayfieldGeometry(PlayfieldGeometry.View(w, h, 0f, inset), RunEngine())
            assertEquals(-inset, lane.stackTop, 0f)
            for (i in 0 until Difficulty.count) {
                val bottom = lane.pivotY - (Difficulty.distance(i) - Difficulty.radius(i)) * lane.scale
                if (bottom >= -inset) assertTrue("balloon $i on $w x $h", lane.shouldDrawBalloon(i, burstOverscan))
            }
        }
    }

    @Test fun popsStayVisibleAndTheArrowLeavesPhonesAndBoards() {
        for ((w, h) in listOf(360f to 620f, 1080f to 1600f, 980f to 720f, 380f to 300f)) {
            for (angle in listOf(0.0, -0.48, 1.88, -32.0)) {
                val run = RunEngine()
                val view = PlayfieldGeometry.View(w, h, 20f, 60f)
                run.view = view
                run.fire(angle, 1)
                for (ms in 0..3600 step 16) {
                    val before = run.popped
                    run.frame(ms * 1_000_000L)
                    val lane = PlayfieldGeometry(view, run)
                    if (run.tip == run.cameraTip) {
                        val tip = run.tip * lane.scale
                        assertTrue(lane.pivotX + tip * sin(Math.toRadians(angle)) in 0.0..w.toDouble())
                        assertTrue(lane.pivotY - tip * cos(Math.toRadians(angle)) in 0.0..h.toDouble())
                    }
                    for (i in before until run.popped) {
                        val r = Difficulty.radius(i) * lane.scale
                        assertTrue(lane.pivotX in r..(w - r))
                        assertTrue(lane.pivotY - Difficulty.distance(i) * lane.scale in r..(h - r))
                    }
                }
                assertSame(view, run.view)
                if (abs(angle) < 0.55) {
                    assertEquals(2, run.level)
                    assertEquals(Stage.Aim, run.stage)
                    assertEquals(30, run.score)
                } else {
                    assertEquals(Stage.Finished, run.stage)
                    assertTrue(PlayfieldGeometry(view, run).cleared(run.tip, run.angle))
                }
            }
        }
    }
}
