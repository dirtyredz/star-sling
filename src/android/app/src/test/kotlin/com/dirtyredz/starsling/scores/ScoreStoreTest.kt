package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class ScoreStoreTest {
    @Test fun recentNamesZeroMaximaAndTies() {
        fun name(s: String) = PlayerName.parse(s)!!
        val first = emptyList<Best>().record(name("Ava"), 0, 200L)
        assertEquals(0, first.single().score)
        val rows = first.record(name("AVA"), 40, 24200L).record(name("Pip"), 40, 24200L)
            .record(name("Kim"), 1, 2200L).record(name("ava"), 3, 6200L)
        assertEquals("ava", rows.first().player.display)
        assertEquals(listOf("ava", "pip", "kim"), rows.standings().map { it.player.key })
        assertEquals(40, rows.first().score)
        assertEquals(24200L, rows.first().durationMs)
        assertEquals(3, rows.rank(1))
        assertEquals(1, rows.rank(40))
    }

    @Test fun pendingBestKeepsItsDurationUntilImproved() {
        val ava = PlayerName.parse("Ava")!!
        val pending = listOf(Best(ava, 30, pending = true, recent = true, durationMs = 3100L))
        assertEquals(pending, pending.record(ava, 29, 3000L).record(ava, 30, 5000L))
        val improved = pending.record(ava, 40, 6500L)
        assertEquals(Best(ava, 40, pending = true, recent = true, durationMs = 6500L), improved.single())
        val local = improved.record(ava, 10000, 2000000L).single()
        assertEquals(10000, local.score)
        assertFalse(local.pending)
    }
}
