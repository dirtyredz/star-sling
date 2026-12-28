package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class StandingsLayoutTest {
    private val ava = requireNotNull(PlayerName.parse("Ava"))
    private val sam = requireNotNull(PlayerName.parse("Sam"))
    private val rows = listOf(Best(ava, 30), Best(sam, 0))

    private val names = listOf("Ava", "Sam", "Kim", "Lee").map { requireNotNull(PlayerName.parse(it)) }
    private val four = names.mapIndexed { i, name -> Best(name, 40 - i) }

    @Test fun familyPhoneStandsTheTopThreeAboveTheRestAndAllStayPlayable() {
        val scores = phoneStandings(four, emptyList(), null, configured = true, joined = true)
        assertEquals(names.take(3), scores.podium.map { it.player })
        assertEquals(names.drop(3), scores.list.map { it.player })
        assertEquals(4, four.rank(scores.list.first().best!!.score))
        assertTrue((scores.podium + scores.list).all { it.offersPlay })
    }

    @Test fun onlyTheDeviceTabOfAnOnlineBuildHasNoPodium() {
        val device = phoneStandings(rows, emptyList(), null, configured = true, joined = false)
        assertTrue(device.podium.isEmpty())
        assertEquals(listOf(30, 0), device.list.map { it.best?.score })
    }

    @Test fun unconfiguredScoresKeepOnlyTheCurrentPlayerShortcut() {
        val local = phoneStandings(rows, emptyList(), PlayerName.parse("SAM"), configured = false, joined = false)
        assertEquals(listOf(false, true), local.podium.map { it.offersPlay })
        assertTrue(local.list.isEmpty())
        val firstTurn = phoneStandings(emptyList(), emptyList(), ava, configured = false, joined = false)
        assertEquals(PhoneStanding(ava, null, offersPlay = true), firstTurn.list.single())
    }

    @Test fun unplayedFamilyPlayerAppearsOnceWithoutARank() {
        val family = phoneStandings(rows.take(1), listOf(sam), sam, configured = true, joined = true)
        assertEquals(listOf(ava), family.podium.map { it.player })
        assertEquals(listOf(PhoneStanding(sam, null, offersPlay = true)), family.list)
    }

    @Test fun namesWithoutAScoreSitBelowEveryRankedRow() {
        val kim = names[2]
        val family = phoneStandings(four, listOf(requireNotNull(PlayerName.parse("Max"))), null,
            configured = true, joined = true)
        assertEquals(listOf("Lee", "Max"), family.list.map { it.player.display })
        val device = phoneStandings(rows, listOf(kim), null, configured = true, joined = false)
        assertEquals(listOf(ava, sam, kim), device.list.map { it.player })
    }

    @Test fun wallBoardListsNamesWithoutAScoreBelowThePodiumAndRows() {
        val max = requireNotNull(PlayerName.parse("Max"))
        val wall = phoneStandings(four, listOf(max), null, configured = false, joined = false)
        assertEquals(names.take(3), wall.podium.map { it.player })
        assertEquals(listOf(names[3], max), wall.list.map { it.player })
        assertNull(wall.list.last().best)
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
