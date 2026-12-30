package com.dirtyredz.starsling.players

import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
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
        driver.earnBest("Robin")
        driver.launch { driver.makePrimary("Robin") }
        driver.launch {
            ui.onNodeWithText("Play").performScrollTo().performClick()
            ui.onNodeWithText("Choose a level").assertIsDisplayed()
            val levels = ui.onAllNodes(hasClickAction()).fetchSemanticsNodes().flatMap { node ->
                node.config.getOrNull(SemanticsProperties.Text).orEmpty().mapNotNull { it.text.toIntOrNull() }
            }
            // Best 61 reached level 3: the picker offers every level up to best / 30 + 1.
            check(levels.sorted() == listOf(1, 2, 3)) { "Offered $levels" }
            levels.forEach { ui.onNodeWithText(it.toString()).assertIsDisplayed().assertIsEnabled() }
            // Backing out without picking leaves the picker to be offered again.
            tap("Back")
            tap("Play")
            ui.onNodeWithText("Choose a level").assertIsDisplayed()
            systemBack()
            tap("Play")
            startWith("2", 2, 30)
            missTurn(2)
            startWith("Play again", 2, 30)
            missTurn(2)
            tap("Main menu")
            startWith("Play", 2, 30)
            missTurn(2)
            systemBack()
            assertHubFits()
            tap("Change level")
            startWith("1", 1, 0)
            missTurn(1)
        }
        driver.launch {
            startWith("Play", 1, 0)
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
