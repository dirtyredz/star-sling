package com.dirtyredz.starsling.store

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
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
        driver.launch {
            selectNewPlayer("Nico")
            tap("Open Store")
            val screen = ui.onRoot().getUnclippedBoundsInRoot()
            if (screen.right - screen.left in 359.dp..361.dp && screen.bottom - screen.top in 799.dp..801.dp) {
                val footer = ui.onNodeWithText("Back to Nico").getUnclippedBoundsInRoot()
                for (title in listOf("Tide Gates", "Comet Ridge")) {
                    val card = ui.onNodeWithText(title).getUnclippedBoundsInRoot()
                    check(card.bottom <= footer.top) { "$title ends at ${card.bottom}, footer starts at ${footer.top}" }
                }
            }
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
            playMiss()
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
            ui.onNodeWithContentDescription("Back").performClick()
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
