package com.dirtyredz.starsling.store

import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Test

class StoreLayoutTest {
    @Test fun phoneTabsWrapInPairsAndWallKeepsThreeTabs() {
        val gear = listOf(Category.Background, Category.Launcher, Category.Balloons)
        val phone = gear + Category.Picture
        assertEquals(listOf(phone), categoryRows(false, 360.dp, 1f, 1f))
        assertEquals(phone.chunked(2), categoryRows(false, 412.dp, 1f, 1.6f))
        assertEquals(phone.chunked(2), categoryRows(false, 320.dp, 1f, 1f))
        assertEquals(listOf(gear), categoryRows(true, 412.dp, 1f, 1.6f))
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
        assertTrue(rowsFill(2, 600.dp, 1f, 1f, saved = false))
        assertFalse(rowsFill(2, 600.dp, 1f, 1f, saved = true))
        assertFalse(rowsFill(2, 752.dp, 1f, 2f, saved = false))
    }
}
