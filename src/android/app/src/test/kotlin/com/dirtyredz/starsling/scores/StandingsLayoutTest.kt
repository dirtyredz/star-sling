package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class StandingsLayoutTest {
    private val ava = requireNotNull(PlayerName.parse("Ava"))
    private val sam = requireNotNull(PlayerName.parse("Sam"))
    private val rows = listOf(Best(ava, 30), Best(sam, 0))

    @Test fun onlyJoinedScoresHaveMenusAndZeroStillRanks() {
        val family = phoneStandings(rows, emptyList(), ava, configured = true, joined = true)
        assertTrue(family.all { it.offersPlay && it.offersMenu })
        assertEquals(listOf(30, 0), family.map { it.best?.score })
        val device = phoneStandings(rows, emptyList(), null, configured = true, joined = false)
        assertTrue(device.all { it.offersPlay && !it.offersMenu })
    }

    @Test fun unconfiguredScoresKeepOnlyTheCurrentPlayerShortcut() {
        val local = phoneStandings(rows, emptyList(), PlayerName.parse("SAM"), configured = false, joined = false)
        assertEquals(listOf(false, true), local.map { it.offersPlay })
        assertFalse(local.any { it.offersMenu })
        val firstTurn = phoneStandings(emptyList(), emptyList(), ava, configured = false, joined = false)
        assertEquals(PhoneStanding(ava, null, offersPlay = true, offersMenu = false), firstTurn.single())
    }

    @Test fun unplayedFamilyPlayerAppearsOnceWithoutARank() {
        val family = phoneStandings(rows.take(1), listOf(sam), sam, configured = true, joined = true)
        assertEquals(listOf(sam, ava), family.map { it.player })
        assertEquals(PhoneStanding(sam, null, offersPlay = true, offersMenu = true), family.first())
    }

    @Test fun leaveRoomForNamesBetweenRankAndScore() {
        for (width in listOf(380f, 512f)) {
            val zoom = (width + 32f) / 410f
            assertFalse(stackScore(width, zoom, 1f))
            assertTrue(stackScore(width, zoom, 1.5f))
        }
        assertTrue(stackScore(288f, 1f, 1f))
    }
}
