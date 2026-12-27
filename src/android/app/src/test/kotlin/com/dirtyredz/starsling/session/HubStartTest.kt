package com.dirtyredz.starsling.session

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.scores.ReachedLevels
import org.junit.Assert.*
import org.junit.Test

class HubStartTest {
    private val ava = PlayerName.parse("Ava")!!
    private val saved = mutableMapOf<String, Int>()
    private val levels = ReachedLevels({ saved[it] ?: 1 }) { key, level -> saved[key] = level }

    @Test fun aRememberedLevelDoesNotOutliveTheHistoryThatUnlockedIt() {
        levels.record(ava, 2)
        assertEquals(2, hubStartLevel(2, levels.highestStart(ava, 0)))
        // Leaving a family board clears its levels; the process still remembers the pick.
        saved.clear()
        assertEquals(1, hubStartLevel(2, levels.highestStart(ava, 0)))
    }

    @Test fun thePickerIsOfferedUntilALevelIsPicked() {
        assertNull(hubStartLevel(null, 3))
        assertEquals(2, hubStartLevel(2, 3))
        assertEquals(1, hubStartLevel(null, 1))
    }
}
