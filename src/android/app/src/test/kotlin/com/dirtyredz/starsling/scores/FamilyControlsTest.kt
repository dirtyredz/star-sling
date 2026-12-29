package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.mainMenuBoardAction
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class FamilyControlsTest {
    private val sources = File("src/main/kotlin").walk().filter { it.extension == "kt" }.toList()

    @Test fun noScreenOffersHideOrReport() {
        assertTrue(sources.any { it.name == "BoardScreen.kt" })
        val label = Regex("\"[^\"\\n]*\\b([Hh]ide|[Rr]eport|[Uu]nhide)\\b")
        assertEquals(emptyList<String>(), sources.filter { label.containsMatchIn(it.readText()) }.map { it.name })
    }

    @Test fun aJoinedBoardIsNotManagedFromTheMainMenu() {
        for (boardMode in listOf(false, true)) assertNull(mainMenuBoardAction(true, joined = true, boardMode))
        assertEquals("Online options", mainMenuBoardAction(true, joined = false, boardMode = false))
        val wallList = sources.single { it.name == "BoardPlayerList.kt" }.readText()
        assertFalse(wallList.contains("Manage board"))
    }

    @Test fun manageBoardScrollsWithThePhoneListAndStaysInTheWallFooter() {
        val screen = sources.single { it.name == "LeaderboardScreen.kt" }.readText()
        assertTrue(screen.substringBefore("footer = {").contains("flushBottom = !board && session.joined"))
        val footer = screen.substringAfter("footer = {").substringBefore("if (session.configured")
        assertTrue(footer.contains("if (board && session.joined) MenuAction(\"Manage board\""))
        val phoneList = screen.substringAfter("if (!board) {").substringBefore("return@TitledMenu")
        assertTrue(phoneList.substringAfter("PhoneStandings(").contains("\"Manage board\""))
    }

    @Test fun nothingSwitchesAJoinedDeviceToDeviceScores() {
        assertEquals(emptyList<String>(), sources.filter { "selectFamily" in it.readText() }.map { it.name })
    }

    @Test fun manageBoardUsesTheSharedHeader() {
        val screen = sources.single { it.name == "BoardScreen.kt" }.readText()
        assertTrue(screen.contains("TitledMenu("))
        assertFalse(screen.contains("Action(\"Back\""))
    }
}
