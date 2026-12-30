package com.dirtyredz.starsling.players

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class PhoneHomeTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test
    fun primaryPlayerHasTheHomeAndReadOnlyScores() {
        val driver = ShotDriver(ui)
        driver.launch {
            selectNewPlayer("Tam")
            playMiss()
            driver.makePrimary("Tam")
        }
        driver.launch { selectNewPlayer("Wren") }
        driver.launch {
            assertOnePlayerHome()
            ui.onNode(hasSetTextAction()).assertDoesNotExist()
            // A recent player who is not primary stays off the home.
            ui.onNodeWithText("Wren").assertDoesNotExist()
            driver.makePrimary("Wren")
        }
        driver.launch {
            assertOnePlayerHome()
            ui.onNodeWithText("Wren").assertExists()
            ui.onNodeWithText("Change level").assertDoesNotExist()
            playMiss()
            tap("Main menu")
            tap("Device scores")
            ui.onNodeWithText("Wren").assertExists()
            systemBack()
            assertOnePlayerHome()
            playMiss()
            tap("Device scores")
            ui.onNodeWithText("Play as Wren").assertDoesNotExist()
            ui.onNodeWithText("Hide here").assertDoesNotExist()
            ui.onNodeWithText("Tam").assertHasNoClickAction()
            systemBack()
            ui.onNodeWithText("Game complete!").assertExists()
            tap("Device scores")
            tap("Wren")
            ui.onNodeWithText("Open Store").assertHasClickAction()
            ui.onNodeWithContentDescription("Back").assertDoesNotExist()
            tap("Device scores")
            ui.onNodeWithText("Scores").assertIsDisplayed()
            systemBack()
            assertOnePlayerHome()
        }
    }

    private fun assertOnePlayerHome() {
        ui.onNodeWithText("Play").assertHasClickAction()
        ui.onNodeWithText("Open Store").assertHasClickAction()
        for (text in listOf("Show more players", "Add a player", "Change primary player")) {
            ui.onNodeWithText(text).assertDoesNotExist()
        }
    }

    private fun tap(text: String) {
        ui.onNodeWithText(text).performScrollTo().performClick()
    }
}
