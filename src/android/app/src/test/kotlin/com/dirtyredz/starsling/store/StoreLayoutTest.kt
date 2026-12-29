package com.dirtyredz.starsling.store

import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class StoreLayoutTest {
    @Test fun phoneStoreAndHomeUseTheSamePictureEditor() {
        val root = File("src/main/kotlin/com/dirtyredz/starsling")
        val store = root.resolve("store/StoreScreen.kt").readText()
        val home = root.resolve("players/NameScreen.kt").readText()
        assertTrue("if (!board) {" in store.substringAfter("}, footer = {").substringBefore("Categories(category)"))
        assertTrue("PlayerPictureArt(model.picture(player)" in store)
        assertTrue("EditPlayerPicture(model, player" in store)
        assertTrue("EditPlayerPicture(model, selected" in home)
    }

    @Test
    fun onlyShortGridsThatFitStretchToTheBottom() {
        // A 360x800dp phone, less its system bars.
        assertTrue(rowsFill(2, 752.dp, 1f, 1f, saved = false))
        assertTrue(rowsFill(2, 752.dp, 1f, 1f, saved = true))
        // Backgrounds scroll, so they keep the fixed previews that leave the next row peeking.
        assertFalse(rowsFill(5, 752.dp, 1f, 1f, saved = false))
        // Short windows and large text scroll instead of squeezing the cards.
        assertFalse(rowsFill(2, 500.dp, 1f, 1f, saved = false))
        assertFalse(rowsFill(2, 600.dp, 1f, 1f, saved = false))
        assertFalse(rowsFill(2, 752.dp, 1f, 2f, saved = false))
    }
}
