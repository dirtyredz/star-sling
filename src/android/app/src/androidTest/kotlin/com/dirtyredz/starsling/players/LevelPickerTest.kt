package com.dirtyredz.starsling.players

import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.play.ShotDriver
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
        driver.launch {
            ui.onNodeWithText("Robin").assertHasClickAction().performClick()
            ui.onNodeWithText("Play").performScrollTo().performClick()
            ui.onNodeWithText("Choose a level").assertIsDisplayed()
            val levels = ui.onAllNodes(hasClickAction()).fetchSemanticsNodes().flatMap { node ->
                node.config.getOrNull(SemanticsProperties.Text).orEmpty().mapNotNull { it.text.toIntOrNull() }
            }
            // Best 61 reached level 3: the picker offers every level up to best / 30 + 1.
            check(levels.sorted() == listOf(1, 2, 3)) { "Offered $levels" }
            levels.forEach { ui.onNodeWithText(it.toString()).assertIsDisplayed().assertIsEnabled() }
            ui.mainClock.autoAdvance = false
            ui.onNodeWithText("2").performClick()
            assertStart(2, 30)
        }
    }
}
