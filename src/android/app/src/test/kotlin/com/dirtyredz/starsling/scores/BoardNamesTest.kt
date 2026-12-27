package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class BoardNamesTest {
    @Test fun allLocalPlayersRemainSelectableBeyondThreeInCanonicalOrder() {
        fun name(value: String) = PlayerName.parse(value)!!
        val played = listOf("Ana", "Bea", "Cam", "Dee").map(::name)
        val remembered = listOf("DEE", "Eve", "eve", "Fox", "Gus", "Hal").map(::name)
        val rows = (played + remembered.takeLast(3)).map { Best(it, 0, recent = true) } +
            Best(name("Remote"), 10)
        val state = NameState(hidden = setOf("fox"), removed = setOf("gus"), unavailable = setOf("hal"))
        val players = state.recents(rows, remembered)
        assertEquals(played + remembered[1], players)
        assertEquals(remembered.take(2), state.recents(emptyList(), remembered))
    }

    @Test fun rosterUsesCanonicalVisibilityAndNeverCreatesRecents() {
        val ava = PlayerName.parse("Ava")!!
        val again = PlayerName.parse("AVA")!!
        val state = NameState(confirmed = setOf(ava.key))
        val roster = listOf(ava, again)
        assertEquals(listOf(ava), state.unscored(roster, emptyList()))
        assertTrue(state.unscored(roster, listOf(Best(again, 0))).isEmpty())
        assertTrue(state.recents(emptyList(), emptyList()).isEmpty())
        assertTrue(state.missing(listOf(Standing(again, null))).isEmpty())
        val absent = state.missing(emptyList())
        assertEquals(setOf(ava.key), absent)
        assertTrue(state.copy(unavailable = absent).unscored(roster, emptyList()).isEmpty())
        assertTrue(state.copy(hidden = absent).unscored(roster, emptyList()).isEmpty())
        assertTrue(state.copy(removed = absent).unscored(roster, emptyList()).isEmpty())
    }

    @Test fun persistedHideExcludesEveryPresentationUntilNameFreeRestore() {
        val player = PlayerName.parse("Mivu")!!
        val rows = listOf(Best(player, 48, recent = true))
        val persisted = mutableSetOf<String>()
        fun reopen() = NameState(setOf(player.key), persisted.toSet())
        persisted.add(player.key)
        val hidden = reopen()
        assertTrue(hidden.present(rows).isEmpty())
        assertTrue(hidden.recents(rows, listOf(player)).isEmpty())
        assertFalse(hidden.reportable(player.key))
        assertFalse(hidden.visible(PlayerName.parse("MIVU")!!.key))
        assertTrue(hidden.canUnhide)
        persisted.clear()
        val restored = reopen()
        assertFalse(restored.canUnhide)
        assertEquals(rows, restored.present(rows))
        assertEquals(listOf(player), restored.recents(rows, listOf(player)))
        assertTrue(restored.reportable(player.key))
    }
}
