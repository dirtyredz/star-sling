package com.dirtyredz.starsling.players

import com.dirtyredz.starsling.scores.Best
import com.dirtyredz.starsling.scores.rank
import org.junit.Assert.*
import org.junit.Test

class BoardPlayerListTest {
    private val names = listOf("Ava", "Ben", "Cay", "Dev", "Eve").map { requireNotNull(PlayerName.parse(it)) }

    @Test fun onlyEarnedScoresStandEvenWhenThereAreFewerThanThree() {
        val scores = names.take(3).mapIndexed { index, player -> Best(player, 2 - index) }
        for (count in 0..3) {
            val players = BoardPlayers(scores.takeLast(count))
            assertEquals(scores.takeLast(count), players.top)
            assertTrue(players.listed.isEmpty())
        }
    }

    @Test fun fourthPlayerStartsTheList() {
        val scores = names.mapIndexed { index, player -> Best(player, 50 - index) }
        val players = BoardPlayers(scores.reversed())
        assertEquals(scores.take(3), players.top)
        assertEquals(scores.drop(3), players.listed)
        assertEquals(4, players.standings.rank(players.listed.first().score))
    }

    @Test fun tiesAcrossThePodiumKeepTheirFullBoardRank() {
        val scores = names.zip(listOf(50, 40, 30, 30, 0)) { player, score -> Best(player, score) }
        val players = BoardPlayers(scores.reversed())
        assertEquals(scores.take(3), players.top)
        assertEquals(scores.drop(3), players.listed)
        assertEquals(listOf(3, 5), players.listed.map { players.standings.rank(it.score) })
    }

    @Test fun eightPlayersFitWithBoardChromeAndFooter() {
        // 1080 × 1920 at 160 dpi, reserving 560 dp for system bars, header, title and footer.
        val size = BoardRowSize.forPlayers(8)
        val podiumBudget = 240
        val height = (podiumBudget + 5 * (size.height + size.gap)) * 2
        assertTrue(height <= 1920 - 560)
        assertEquals(size, BoardRowSize.forPlayers(32))
    }

    @Test fun fourPlayersGetLargePicturesAndFiveSwitchToCompactRows() {
        assertEquals(82, BoardRowSize.forPlayers(4).picture)
        assertEquals(60, BoardRowSize.forPlayers(5).picture)
    }
}
