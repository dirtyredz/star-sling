package com.dirtyredz.starsling.players.profiles

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class PhonePlayerSettingsTest {
    private val saved = mutableMapOf<String, String>()
    private fun reopen() = PhonePlayerSettings(saved::get) { key, value ->
        if (value == null) saved.remove(key) else saved[key] = value
    }
    private val ava = PlayerName.parse("Ava")!!
    private val kim = PlayerName.parse("Kim")!!
    private val family = "-board-7.db"

    @Test fun emptyUntilFirstCompletionAndLaterTurnsDoNotReplaceIt() {
        val settings = reopen()
        assertFalse(settings.showMore)
        settings.initialize("", null)
        assertTrue(saved.isEmpty())
        settings.initialize("", ava)
        settings.initialize("", kim)
        assertEquals(ava, reopen().primary("", listOf(kim, ava)))
        assertEquals(listOf(ava.key), saved.values.toList())
    }

    @Test fun upgradeUsesFirstEligiblePlayerAndRestoresCurrentSpellingAfterHiding() {
        val players = listOf(kim, ava)
        reopen().initialize("", players.first())
        assertEquals(ava, reopen().primary("", listOf(ava)))
        assertNull(reopen().primary("", emptyList()))
        reopen().initialize("", ava)
        val renamed = PlayerName.parse("KIM")!!
        assertEquals(renamed, reopen().primary("", listOf(ava, renamed)))
    }

    @Test fun explicitChoiceIsScopedAndOnlyTheSwitchSurvivesCacheDeletion() {
        val settings = reopen()
        val players = listOf(ava, kim)
        settings.initialize("", kim)
        settings.initialize(family, kim)
        settings.showMore = true
        settings.select(family, ava)
        assertTrue(reopen().showMore)
        assertEquals(ava, reopen().primary(family, players))
        assertEquals(kim, reopen().primary("", players))
        settings.clear(family)
        assertTrue(reopen().showMore)
        assertEquals(kim, reopen().primary(family, players.reversed()))
        assertEquals(kim, reopen().primary("", players))
        settings.showMore = false
        assertFalse(reopen().showMore)
    }
}
