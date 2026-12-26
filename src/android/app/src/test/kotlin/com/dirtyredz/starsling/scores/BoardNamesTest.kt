package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class BoardNamesTest {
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
