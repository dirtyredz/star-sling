package com.dirtyredz.starsling.gameplay.play.audio

import com.dirtyredz.starsling.gameplay.game.*
import com.dirtyredz.starsling.session.Screen
import org.junit.Assert.*
import org.junit.Test

class SoundCuesTest {
    private fun sounds(run: RunEngine, vararg frames: Long): List<Sound> {
        var heard = Heard(run)
        return frames.flatMap {
            run.frame(it)
            val now = Heard(run)
            runCues(heard, now).also { heard = now }
        }
    }

    private fun play(angle: Double): List<Cue> {
        val run = RunEngine()
        run.frame(0)
        val before = Heard(run)
        run.fire(angle, 1)
        val after = runCues(before, Heard(run)) + sounds(run, *LongArray(400) { (it + 1) * 10_000_000L })
        return after.map { it.cue }
    }

    @Test fun fullClearLaunchesPopsAndCelebratesWithoutAMiss() {
        val cues = play(0.0)
        assertEquals(Cue.Launch, cues.first())
        assertEquals(30, cues.count { it == Cue.Pop })
        assertEquals(Cue.LevelClear, cues.last())
        assertFalse(Cue.Miss in cues)
    }

    @Test fun missSoundsOnceAsTheArrowFliesOff() {
        assertEquals(listOf(Cue.Launch, Cue.Miss), play(32.0))
    }

    @Test fun partialShotMissesAfterItsLastPop() {
        val cues = play(1.88)
        assertTrue(Cue.Pop in cues)
        assertEquals(Cue.Miss, cues.last())
        assertEquals(1, cues.count { it == Cue.Miss })
    }

    @Test fun aFrameCrossingSeveralBalloonsPopsEachAtItsOwnPitch() {
        val run = RunEngine()
        run.frame(0)
        run.fire(0.0, 1)
        sounds(run, 90_000_000L)
        val pops = sounds(run, 210_000_000L)
        assertEquals(listOf(Cue.Pop, Cue.Pop), pops.map { it.cue })
        assertTrue(pops[1].rate > pops[0].rate)
    }

    @Test fun popPitchRisesGentlyAlongAStreak() {
        assertEquals(1f, popRate(1), 0f)
        assertTrue(popRate(10) > popRate(9))
        assertTrue(popRate(Difficulty.count) < 1.5f)
    }

    @Test fun newBestSoundsOnceWhenResultsFirstAppear() {
        assertEquals(Cue.NewBest, screenCue(Screen.Saving, Screen.Results, true))
        assertNull(screenCue(Screen.Saving, Screen.Results, false))
        assertNull(screenCue(Screen.Scores, Screen.Results, true))
    }

    @Test fun leavingTheGameSilencesIt() {
        assertFalse(silences(Screen.Playing, Screen.Saving))
        assertFalse(silences(Screen.Saving, Screen.Results))
        assertTrue(silences(Screen.Playing, Screen.Names))
        assertTrue(silences(Screen.Saving, Screen.Error))
        assertTrue(silences(Screen.Results, Screen.Playing))
        assertTrue(silences(Screen.Results, Screen.Scores))
    }
}
