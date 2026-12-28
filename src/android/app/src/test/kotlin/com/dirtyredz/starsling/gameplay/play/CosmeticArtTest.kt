package com.dirtyredz.starsling.gameplay.play

import com.dirtyredz.starsling.gameplay.game.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Test

class CosmeticArtTest {
    @Test fun launcherIdsAndForkColorsMatchTheApprovedStyles() {
        assertEquals("launcher.star-sling", LauncherStyle.StarSling.id)
        assertEquals("launcher.sunstrike", LauncherStyle.Sunstrike.id)
        assertEquals("launcher.ice-shard", LauncherStyle.IceShard.id)
        assertEquals("launcher.moonbeam", LauncherStyle.Moonbeam.id)
        assertEquals(jewels[1], LauncherStyle.StarSling.accent)
        assertEquals(4, LauncherStyle.entries.map { it.base }.distinct().size)
        assertEquals(4, LauncherStyle.entries.map { it.accent }.distinct().size)
    }

    @Test fun allBalloonMarkingsShareTheCollisionCircleScale() {
        assertEquals("balloon.smiles", BalloonStyle.Smiles.id)
        assertEquals("balloon.starburst", BalloonStyle.Starburst.id)
        assertEquals("balloon.ripples", BalloonStyle.Ripples.id)
        assertEquals("balloon.facets", BalloonStyle.Facets.id)
        for (index in 0 until Difficulty.count) {
            assertEquals(Difficulty.radius(index), 50f * balloonScale(index), .00001f)
        }
    }
}
