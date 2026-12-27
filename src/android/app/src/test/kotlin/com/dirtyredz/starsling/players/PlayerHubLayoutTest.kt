package com.dirtyredz.starsling.players

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class PlayerHubLayoutTest {
    @Test fun storeFollowsChangeLevelAndBackReplacesMainMenu() {
        val screen = File("src/main/kotlin/com/dirtyredz/starsling/players/PlayerHubScreen.kt").readText()
        assertTrue(screen.contains("TitledMenu(null,"))
        assertFalse(screen.contains("\"Main Menu\""))
        assertTrue(screen.indexOf("\"Change level\"") < screen.indexOf("HubButton(play = false"))
    }
}
