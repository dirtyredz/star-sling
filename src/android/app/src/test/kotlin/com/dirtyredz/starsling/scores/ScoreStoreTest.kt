package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class ScoreStoreTest {
    @Test fun recentNamesZeroMaximaAndTies() {
        fun name(s: String) = PlayerName.parse(s)!!
        val first = emptyList<Best>().record(name("Ava"), 0, 200L)
        assertEquals(0, first.single().score)
        val rows = first.record(name("AVA"), 12, 24200L).record(name("Pip"), 12, 24200L)
            .record(name("Kim"), 1, 2200L).record(name("ava"), 3, 6200L)
        assertEquals("ava", rows.first().player.display)
        assertEquals(listOf("ava", "pip", "kim"), rows.standings().map { it.player.key })
        assertEquals(12, rows.first().score)
        assertEquals(3, rows.rank(1))
        assertEquals(1, rows.rank(12))
    }
}
