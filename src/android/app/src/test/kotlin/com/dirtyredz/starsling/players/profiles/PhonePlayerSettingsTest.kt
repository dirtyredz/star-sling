package com.dirtyredz.starsling.players.profiles

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.sharing.*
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

    private val device = Installation(false, Membership(null), true)
    private fun home(state: Installation = device, recent: List<PlayerName> = emptyList(),
                     pictures: List<PlayerName> = emptyList(), keys: Set<String> = emptySet()) =
        reopen().homePlayer(state, recent, pictures, emptyList(), keys) { true }

    @Test fun defaultOnlyInDeviceHistoriesThatCannotBecomeFamily() {
        assertEquals("Player", home()?.display)
        val joined = Installation(true, Membership(0), true, age = DeviceAge.Adult)
        val provisional = joined.copy(provisional = true)
        assertNull(home(provisional))
        assertSame(ava, home(provisional, pictures = listOf(ava)))
        assertNull(home(joined, pictures = listOf(ava)))
        assertSame(kim, home(joined, listOf(kim)))
        assertNull(home(device.copy(age = DeviceAge.Adult, membership = Membership(7))))
        assertEquals("Player", home(joined.copy(enabled = false))?.display)
        assertTrue(saved.isEmpty())
    }

    @Test fun existingHistoryWinsAndKeepsItsSpelling() {
        assertSame(ava, home(pictures = listOf(ava), keys = setOf("ava")))
        assertEquals("kim", home(keys = setOf("kim"))?.key)
        assertSame(kim, home(recent = listOf(kim), pictures = listOf(ava)))
        val named = requireNotNull(PlayerName.parse("PLAYER"))
        assertSame(named, home(pictures = listOf(named)))
        reopen().select("", ava)
        assertSame(ava, home(recent = listOf(kim), pictures = listOf(ava)))
    }

    @Test fun unfinishedTurnRecoversDisplayWithoutChangingTheProgressKey() {
        for (display in listOf("Sage", "Iris", "Player")) {
            val key = display.lowercase()
            val recovered = requireNotNull(home(keys = setOf(key)))
            assertEquals(display, recovered.display)
            assertEquals(key, recovered.key)
        }
        val original = requireNotNull(PlayerName.parse("sAGe"))
        assertSame(original, home(pictures = listOf(original), keys = setOf("sage")))
        assertEquals("ıris", home(keys = setOf("ıris"))?.key)
        assertTrue(saved.isEmpty())
    }

    @Test fun emptyUntilFirstCompletionAndLaterTurnsDoNotReplaceIt() {
        val settings = reopen()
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

    @Test fun explicitChoiceIsScopedAndClearedWithItsCache() {
        val settings = reopen()
        val players = listOf(ava, kim)
        settings.initialize("", kim)
        settings.initialize(family, kim)
        settings.select(family, ava)
        assertEquals(ava, reopen().primary(family, players))
        assertEquals(kim, reopen().primary("", players))
        settings.clear(family)
        assertEquals(kim, reopen().primary(family, players.reversed()))
        assertEquals(kim, reopen().primary("", players))
    }
}
