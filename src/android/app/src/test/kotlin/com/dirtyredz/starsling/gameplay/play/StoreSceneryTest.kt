package com.dirtyredz.starsling.gameplay.play

import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreSceneryTest {
    @Test fun shippedPickerAndSavedNamesStaySeparateFromStoreArt() {
        assertEquals(
            listOf("SunsetClouds", "GlacierLake", "PeachCanyon", "CrystalOrbit", "AuroraPines", "MidnightCity"),
            Scene.entries.map { it.name }
        )
        assertEquals(
            setOf("background.sunset-clouds", "background.glacier-lake", "background.peach-canyon",
                "background.crystal-orbit", "background.aurora-pines", "background.midnight-city"),
            Scene.entries.map { it.id }.toSet()
        )
        assertEquals(
            listOf("background.beacon-bay", "background.windrose-hill", "background.tide-gates", "background.comet-ridge"),
            StoreScene.entries.map { it.id }
        )
    }

    @Test fun foregroundCoversFullTravelOnPhoneAndBoard() {
        for (size in listOf(Size(824f, 1830f), Size(1080f, 1920f), Size(960f, 540f))) {
            val frame = StoreFrame(size)
            assertEquals(size.width, 200f * frame.sx, .001f)
            assertEquals(size.height, frame.top + 200f * frame.sy, .001f)
            assertTrue(frame.top + frame.bottom * frame.sy + skyOffset(Long.MAX_VALUE, size.height) > size.height)
        }
    }

    @Test fun beaconBayUsesTheApprovedPlayAndCardCrops() {
        val play = StoreFrame(Size(412f, 915f))
        assertEquals(503f, play.top, .001f)
        assertEquals(play.sx, play.sy, 0f)
        val card = StoreFrame(Size(160f, 110f), preview = true)
        assertEquals(0f, card.top, .001f)
        assertEquals(110f, card.sy * 165f, .001f)
    }
}
