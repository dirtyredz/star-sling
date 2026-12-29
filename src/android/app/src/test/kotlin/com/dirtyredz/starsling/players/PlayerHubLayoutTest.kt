package com.dirtyredz.starsling.players

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class PlayerHubLayoutTest {
    @Test fun phoneUsesHubButtonsWithAPictureChangeAndNoBackStep() {
        val home = File("src/main/kotlin/com/dirtyredz/starsling/players/PhonePlayerHome.kt").readText()
        val play = home.indexOf("HubButton(play = true")
        val level = home.indexOf("\"Change level\"")
        assertTrue(play >= 0 && play < level && level < home.indexOf("HubButton(play = false"))
        assertTrue("\"Change picture\"" in home)
        assertFalse("Play as " in home || "model::back" in home)
    }

    @Test fun storeFollowsChangeLevelAndBackReplacesMainMenu() {
        val screen = File("src/main/kotlin/com/dirtyredz/starsling/players/PlayerHubScreen.kt").readText()
        assertTrue(screen.contains("TitledMenu(null,"))
        assertFalse(screen.contains("\"Main Menu\""))
        assertTrue(screen.indexOf("\"Change level\"") < screen.indexOf("HubButton(play = false"))
    }
}
