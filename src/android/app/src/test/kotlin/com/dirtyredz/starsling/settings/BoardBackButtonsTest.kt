package com.dirtyredz.starsling.settings

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class BoardBackButtonsTest {
    private fun source(path: String) = File("src/main/kotlin/com/dirtyredz/starsling/$path").readText()

    @Test fun playerBackButtonsArePhoneOnly() {
        assertTrue(source("players/LevelScreen.kt").contains("if (!boardMode) Action(\"Back\""))
        val result = source("gameplay/results/ResultScreen.kt")
        assertTrue(result.contains("if (!boardMode) Action("))
        assertTrue(result.contains("\"Back\" else \"Main menu\""))
    }

    @Test fun storeUsesOnlyTheHeaderBackButton() {
        val store = source("store/StoreScreen.kt")
        assertTrue(store.contains("TitledMenu(\"Store\", model::back"))
        assertFalse(store.contains("\"Back\""))
        val actions = store.substringAfter("actions = {").substringBefore("}, footer")
        assertTrue("MenuControl(\"Settings\"" in actions)
        assertFalse("PlayerPictureArt" in actions)
    }

    @Test fun familyHqLivesInSettingsNotTheMenuFooter() {
        assertFalse(source("settings/TitledMenu.kt").contains("Family HQ"))
        assertTrue(source("settings/SettingsScreen.kt")
            .contains("MenuAction(\"Back to Family HQ\", Cream, click = exitToBoard)"))
    }

    @Test fun gameplayHasNoFamilyHqButtonAndPauseReachesSettings() {
        val play = source("gameplay/play/PlayScreen.kt")
        assertFalse(play.contains("Family HQ"))
        assertTrue(play.contains("Settings\", Cream, onClick = openSettings)"))
    }

    @Test fun levelAndResultHeadersHaveABackArrow() {
        assertTrue(source("StarSlingApp.kt")
            .contains("model::back.takeIf { model.screen in listOf(Screen.Levels, Screen.Results) }"))
        assertTrue(source("settings/SettingsHost.kt").contains("MenuControl(\"Back\", R.drawable.menu_back"))
    }
}
