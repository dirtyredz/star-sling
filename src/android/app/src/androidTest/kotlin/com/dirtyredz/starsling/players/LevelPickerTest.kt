package com.dirtyredz.starsling.players

import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class LevelPickerTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test
    fun relaunchOffersReachedLevelsAndCarriesTheTotal() {
        val driver = ShotDriver(ui)
        // First run, so this class has to run before any other has added a player.
        driver.launch {
            ui.onNode(hasSetTextAction()).performTextInput("Sam")
            ui.onNodeWithText("Pick a picture").performScrollTo().performClick()
            val pictures = mutableSetOf<String>()
            repeat(3) {
                val page = ui.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected))
                    .fetchSemanticsNodes()
                check(page.size == 6)
                page.forEach { pictures.add(it.config[SemanticsProperties.ContentDescription].single()) }
                ui.onNodeWithText("More pictures ›").performScrollTo().performClick()
            }
            check(pictures == PlayerPicture.entries.map { it.name }.toSet())
            ui.onNodeWithText("Edit").performScrollTo().performClick()
            ui.onNode(hasSetTextAction()).assertTextEquals("Sam")
            ui.onNodeWithText("Pick a picture").performScrollTo().performClick()
            ui.onNodeWithText("Cancel").performScrollTo().performClick()
            ui.onNode(hasSetTextAction()).assertExists()
        }
        driver.finishMiss("Wren")
        driver.launch {
            ui.onNodeWithText("Play as Wren").assertHasClickAction()
            assertOnePlayerHome()
        }
        driver.earnBest("Robin")
        driver.launch {
            ui.onNodeWithText("Play as Wren").assertHasClickAction()
            ui.onNodeWithText("Robin").assertDoesNotExist()
            driver.makePrimary("Robin")
        }
        driver.launch {
            assertOnePlayerHome()
            ui.onNodeWithText("Play as Robin").performScrollTo().performClick()
            ui.onNodeWithText("Play").performScrollTo().performClick()
            ui.onNodeWithText("Choose a level").assertIsDisplayed()
            val levels = ui.onAllNodes(hasClickAction()).fetchSemanticsNodes().flatMap { node ->
                node.config.getOrNull(SemanticsProperties.Text).orEmpty().mapNotNull { it.text.toIntOrNull() }
            }
            // Best 61 reached level 3: the picker offers every level up to best / 30 + 1.
            check(levels.sorted() == listOf(1, 2, 3)) { "Offered $levels" }
            levels.forEach { ui.onNodeWithText(it.toString()).assertIsDisplayed().assertIsEnabled() }
            // Backing out without picking leaves the picker to be offered again.
            tap("Back to Robin")
            tap("Play")
            systemBack()
            tap("Play")
            startWith("2", 2, 30)
            missTurn(2)
            startWith("Play again", 2, 30)
            missTurn(2)
            tap("Back to Robin")
            startWith("Play", 2, 30)
            missTurn(2)
            systemBack()
            assertHubFits()
            tap("Change level")
            startWith("1", 1, 0)
            missTurn(1)
            tap("Device scores")
            ui.onNodeWithText("Play as Robin").assertDoesNotExist()
            ui.onNodeWithText("Hide here").assertDoesNotExist()
            ui.onNodeWithText("Wren").assertHasNoClickAction()
            tap("Robin")
            ui.onNodeWithText("Open Store").assertHasClickAction()
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Device scores")
            ui.onNodeWithText("Scores").assertIsDisplayed()
            systemBack()
            ui.onNodeWithText("Play as Robin").assertHasClickAction()
        }
        driver.launch {
            ui.onNodeWithText("Play as Robin").performScrollTo().performClick()
            startWith("Play", 1, 0)
        }
    }

    private fun assertOnePlayerHome() {
        for (text in listOf("Show more players", "Add a player", "Change primary player")) {
            ui.onNodeWithText(text).assertDoesNotExist()
        }
    }

    // No scrolling first: every hub button must already sit inside the viewport.
    private fun assertHubFits() {
        val viewport = ui.onNode(hasScrollAction()).getBoundsInRoot()
        for (text in listOf("Play", "Change level", "Open Store")) {
            val button = ui.onNodeWithText(text).getUnclippedBoundsInRoot()
            check(button.top >= viewport.top && button.bottom <= viewport.bottom) {
                "$text spans ${button.top} to ${button.bottom}, viewport ${viewport.top} to ${viewport.bottom}"
            }
        }
    }

    private fun tap(text: String) {
        ui.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun ShotDriver.startWith(button: String, level: Int, total: Int) {
        val node = ui.onNodeWithText(button).performScrollTo()
        ui.mainClock.autoAdvance = false
        node.performClick()
        assertStart(level, total)
    }
}
