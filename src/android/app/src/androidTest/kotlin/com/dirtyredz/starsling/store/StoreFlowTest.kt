package com.dirtyredz.starsling.store

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.play.ShotDriver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class StoreFlowTest {
    @get:Rule val ui = createEmptyComposeRule()

    private fun tap(text: String) {
        ui.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun checkHub() {
        for (title in listOf("Beacon Bay", "Sunstrike", "Starburst")) {
            ui.onNodeWithText(title).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun unlocksFollowThePlayerAcrossTurnsAndRelaunch() {
        val driver = ShotDriver(ui)
        driver.earnBest("Nico") {
            tap("Open Store")
            tap("Tide Gates")
            tap("Beacon Bay")
            ui.onNodeWithText("Beacon Bay").assertIsSelected().assert(hasText("Just unlocked!"))
            ui.mainClock.advanceTimeBy(2000)
            ui.onNodeWithText("Beacon Bay").assert(hasText("Unlocked"))
            ui.onNodeWithText("Tide Gates").assertIsNotSelected().assert(hasText("Select"))
            tap("Launchers")
            tap("Sunstrike")
            tap("Balloons")
            tap("Starburst")
            ui.onNodeWithText("Back to Nico").performClick()
            checkHub()
        }
        driver.launch {
            val more = ui.onNodeWithText("Show more players")
            val expand = isOff().matches(more.fetchSemanticsNode())
            if (expand) more.performClick()
            tap("Nico")
            checkHub()
            tap("Open Store")
            ui.onNodeWithText("Backgrounds").assertIsSelected()
            tap("Tide Gates")
            ui.onNodeWithText("Tide Gates").assertIsSelected().assert(hasText("Unlocked"))
            ui.onNodeWithContentDescription("Back").performClick()
            ui.onNodeWithText("Tide Gates").assertExists()
            tap("Switch player")
            more.assertIsOn()
            if (expand) more.performClick()
            selectNewPlayer("Sage")
            ui.onNodeWithText("Sunset Clouds").assertExists()
            ui.onNodeWithText("Smiles").assertExists()
            tap("Open Store")
            ui.onNodeWithText("Beacon Bay").assert(hasText("Unlock & use"))
        }
    }
}
