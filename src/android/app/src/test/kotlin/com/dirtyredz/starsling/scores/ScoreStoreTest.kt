package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class ScoreStoreTest {
    @Test fun recentNamesZeroMaximaAndTies() {
        fun name(s: String) = PlayerName.parse(s)!!
        val first = emptyList<Best>().record(name("Ava"), 0)
        assertEquals(0, first.single().score)
        val rows = first.record(name("AVA"), 12).record(name("Pip"), 12)
            .record(name("Kim"), 1).record(name("ava"), 3)
        assertEquals("ava", rows.first().player.display)
        assertEquals(listOf("ava", "pip", "kim"), rows.standings().map { it.player.key })
        assertEquals(12, rows.first().score)
        assertEquals(3, rows.rank(1))
        assertEquals(1, rows.rank(12))
    }
}
