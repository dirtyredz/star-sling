package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.game.RunEngine
import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class ReachedLevelsTest {
    private val ava = PlayerName.parse("Ava")!!
    private val saved = mutableMapOf<String, Int>()
    private fun levels() = ReachedLevels({ saved[it] ?: 1 }) { key, level -> saved[key] = level }

    @Test fun aLevelReachedInAnUnfinishedRunCanBeStartedAfterRestart() {
        val levels = levels()
        val run = RunEngine(1) { levels.record(ava, it) }
        run.frame(0)
        run.frame(500_000_000)
        run.fire(0.0, 1)
        run.frame(5_000_000_000)
        assertEquals(2, run.level)
        assertEquals(2, levels().highestStart(PlayerName.parse("AVA")!!, 0))
    }

    @Test fun existingBestsStillUnlockTheirLevels() {
        assertEquals(3, levels().highestStart(ava, 65))
        assertTrue(saved.isEmpty())
        levels().record(ava, 5)
        levels().record(ava, 2)
        assertEquals(5, levels().highestStart(ava, 65))
    }
}
