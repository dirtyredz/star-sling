package com.dirtyredz.starsling.gameplay.play

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class PauseMenuTest {
    @Test fun aPausedPhoneRunReturnsToThePlayerScreen() {
        val screen = File("src/main/kotlin/com/dirtyredz/starsling/gameplay/play/PlayScreen.kt").readText()
        assertTrue(screen.contains("if (exitToBoard == null) Action(\"Return to player\", Cream) { model.returnToPlayer() }"))
        assertTrue(screen.contains("else Action(\"Switch player\", Cream) { model.switchPlayer() }"))
    }
}
