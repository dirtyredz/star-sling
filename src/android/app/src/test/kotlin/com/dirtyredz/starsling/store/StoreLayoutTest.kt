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

    @Test fun phoneShowsThreeColumnsUntilTextIsLarge() {
        assertEquals(3, storeColumns(false, 1f))
        assertEquals(3, storeColumns(false, 1.15f))
        assertEquals(2, storeColumns(false, 1.3f))
        assertEquals(2, storeColumns(true, 1f))
    }
}
