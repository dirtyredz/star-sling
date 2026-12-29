package com.dirtyredz.starsling.store

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
import org.junit.Assert.assertEquals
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

    /** Item cards wholly inside the scrolling area, counted without scrolling. */
    private fun cardsInView(): Int {
        val viewport = ui.onNode(hasScrollAction()).fetchSemanticsNode().boundsInRoot
        val cards = hasClickAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.StateDescription)
        return ui.onAllNodes(cards).fetchSemanticsNodes().count {
            val top = it.positionInRoot.y
            top >= viewport.top && top + it.size.height <= viewport.bottom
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
        ui.onNodeWithText("Rocket").assertIsSelected().assert(hasText("✓  Selected"))
        ui.onNodeWithText("Fox").assertIsNotSelected().assert(hasText("Select"))
        ui.onNodeWithContentDescription("Back").performClick()
    }

    @Test
    fun unlocksFollowThePlayerAcrossTurnsAndRelaunch() {
        val driver = ShotDriver(ui)
        driver.launch {
            selectNewPlayer("Nico")
            ui.onNodeWithText("Change picture").assertDoesNotExist()
            tap("Open Store")
            ui.onNodeWithText("Player picture").assertDoesNotExist()
            tap("Pictures")
            tap("Rocket")
            awaitSelection("Rocket")
            ui.onNodeWithText("Fox").assert(hasText("Free"))
            tap("Fox")
            awaitSelection("Fox")
            ui.onNodeWithText("Fox").assert(hasText("Unlocked!"))
            ui.mainClock.advanceTimeBy(2000)
            ui.onNodeWithText("Fox").assert(hasText("✓  Selected"))
            ui.onNodeWithText("Rocket").assertIsNotSelected().assert(hasText("Select"))
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Open Store")
            tap("Pictures")
            tap("Rocket")
            awaitSelection("Rocket")
            ui.onNodeWithText("Rocket").assert(hasText("✓  Selected"))
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Open Store")
            ui.onNodeWithText("Back").assertDoesNotExist()
            ui.onNodeWithText("Unlocked items belong to", substring = true).assertDoesNotExist()
            // The phone grid on a 360x800dp screen: three rows of three, or every item when there are fewer.
            val screen = ui.onRoot().getUnclippedBoundsInRoot()
            if (screen.right - screen.left in 359.dp..361.dp && screen.bottom - screen.top in 799.dp..801.dp) {
                for ((tab, count) in listOf("Pictures" to 9, "Launchers" to 4, "Balloons" to 4, "Backgrounds" to 9)) {
                    tap(tab)
                    assertEquals(tab, count, cardsInView())
                }
            }
            tap("Tide Gates")
            tap("Beacon Bay")
            ui.onNodeWithText("Beacon Bay").assertIsSelected().assert(hasText("Unlocked!"))
            ui.mainClock.advanceTimeBy(2000)
            ui.onNodeWithText("Beacon Bay").assert(hasText("✓  Selected"))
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
            ui.onNodeWithText("Tide Gates").assertIsSelected().assert(hasText("✓  Selected"))
            ui.onNodeWithContentDescription("Back").performClick()
            tap("Open Store")
            ui.onNodeWithText("Tide Gates").assertIsSelected()
            ui.onNodeWithContentDescription("Back").performClick()
            ui.onNodeWithContentDescription("Back").assertDoesNotExist()
            ui.onNodeWithText("Play").assertHasClickAction()
            selectNewPlayer("Sage")
            tap("Open Store")
            ui.onNodeWithText("Sunset Clouds").assertIsSelected()
            ui.onNodeWithText("Beacon Bay").assert(hasText("Free"))
            tap("Balloons")
            ui.onNodeWithText("Smiles").assertIsSelected()
            tap("Pictures")
            ui.onNodeWithText("Fox").assert(hasText("Free"))
            ui.onNodeWithText("Rocket").assert(hasText("Free"))
        }
    }
}
