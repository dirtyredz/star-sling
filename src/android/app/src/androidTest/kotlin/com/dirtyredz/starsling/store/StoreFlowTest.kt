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

    private fun awaitSelection(title: String) {
        ui.waitUntil(10_000) {
            ui.onAllNodes(hasText(title) and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun checkStoreSelections() {
        tap("Open Store")
        ui.onNodeWithText("Beacon Bay").assertIsSelected()
        tap("Launchers")
        ui.onNodeWithText("Sunstrike").assertIsSelected()
        tap("Balloons")
        ui.onNodeWithText("Starburst").assertIsSelected()
        tap("Pictures")
        ui.onNodeWithText("Rocket").assertIsSelected().assert(hasText("Unlocked"))
        ui.onNodeWithText("Fox").assertIsNotSelected().assert(hasText("Select"))
        ui.onNodeWithContentDescription("Back").performClick()
    }

    @Test
    fun unlocksFollowThePlayerAcrossTurnsAndRelaunch() {
        val driver = ShotDriver(ui)
        driver.launch {
            selectNewPlayer("Nico")
            tap("Change picture")
            ui.onNodeWithContentDescription("Rocket").performScrollTo().performClick()
            ui.waitUntil(10_000) { ui.onAllNodesWithText("Change picture").fetchSemanticsNodes().isNotEmpty() }
            tap("Open Store")
            ui.onNodeWithText("Player picture").assertDoesNotExist()
            tap("Pictures")
            ui.onNodeWithText("Rocket").assertIsSelected().assert(hasText("Unlocked"))
            ui.onNodeWithText("Fox").assert(hasText("Free")).assert(hasText("Unlock & use"))
            tap("Fox")
            awaitSelection("Fox")
            ui.onNodeWithText("Fox").assert(hasText("Just unlocked!"))
            ui.mainClock.advanceTimeBy(2000)
            ui.onNodeWithText("Fox").assert(hasText("Unlocked"))
            ui.onNodeWithText("Rocket").assertIsNotSelected().assert(hasText("Select"))
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Change picture")
            ui.onNodeWithContentDescription("Fox").assertIsSelected()
            tap("Cancel")
            tap("Open Store")
            tap("Pictures")
            tap("Rocket")
            awaitSelection("Rocket")
            ui.onNodeWithText("Rocket").assert(hasText("Unlocked"))
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Change picture")
            ui.onNodeWithContentDescription("Rocket").assertIsSelected()
            tap("Cancel")
            tap("Open Store")
            ui.onNodeWithText("Back").assertDoesNotExist()
            ui.onNodeWithText("Unlocked items belong to", substring = true).assertDoesNotExist()
            val screen = ui.onRoot().getUnclippedBoundsInRoot()
            if (screen.right - screen.left in 359.dp..361.dp && screen.bottom - screen.top in 799.dp..801.dp) {
                val viewport = ui.onNode(hasScrollAction()).getBoundsInRoot()
                for (title in listOf("Tide Gates", "Comet Ridge")) {
                    val card = ui.onNodeWithText(title).getUnclippedBoundsInRoot()
                    check(card.bottom <= viewport.bottom) { "$title ends at ${card.bottom}, viewport ends at ${viewport.bottom}" }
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
            systemBack()
            ui.onNodeWithText("Open Store").assertHasClickAction()
            checkStoreSelections()
            makePrimary("Nico")
        }
        driver.launch {
            checkStoreSelections()
            playMiss()
            tap("Main menu")
        }
        driver.launch {
            checkStoreSelections()
            tap("Open Store")
            ui.onNodeWithText("Backgrounds").assertIsSelected()
            tap("Tide Gates")
            ui.onNodeWithText("Tide Gates").assertIsSelected().assert(hasText("Unlocked"))
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Open Store")
            ui.onNodeWithText("Tide Gates").assertIsSelected()
            ui.onNodeWithContentDescription("Back").performClick()
            ui.onNodeWithContentDescription("Back").assertDoesNotExist()
            ui.onNodeWithText("Play").assertHasClickAction()
            selectNewPlayer("Sage")
            tap("Open Store")
            ui.onNodeWithText("Sunset Clouds").assertIsSelected()
            ui.onNodeWithText("Beacon Bay").assert(hasText("Unlock & use"))
            tap("Balloons")
            ui.onNodeWithText("Smiles").assertIsSelected()
            tap("Pictures")
            ui.onNodeWithText("Fox").assert(hasText("Unlock & use"))
            ui.onNodeWithText("Rocket").assert(hasText("Unlock & use"))
        }
    }
}
