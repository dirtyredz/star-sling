package com.dirtyredz.starsling.players

import org.junit.Assert.*
import org.junit.Test

class BoardPlayerListTest {
    @Test fun eightPlayersFitWithBoardChromeAndFooter() {
        // 1080 × 1920 at 160 dpi, reserving 560 dp for system bars, header, title and footer.
        val size = BoardRowSize.forPlayers(8)
        val height = (8 * size.height + 7 * size.gap) * 2
        assertTrue(height <= 1920 - 560)
        assertEquals(size, BoardRowSize.forPlayers(32))
    }

    @Test fun fourPlayersGetLargePicturesAndFiveSwitchToCompactRows() {
        assertEquals(82, BoardRowSize.forPlayers(4).picture)
        assertEquals(52, BoardRowSize.forPlayers(5).picture)
    }
}
