package com.dirtyredz.starsling.play

import org.junit.Assert.assertEquals
import org.junit.Test

class SkyTest {
    @Test
    fun levelsCycleInOrderAndDirectStartsUseTheSameScene() {
        val cycle = listOf(
            Scene.SunsetClouds, Scene.GlacierLake, Scene.PeachCanyon,
            Scene.CrystalOrbit, Scene.AuroraPines, Scene.MidnightCity
        )
        assertEquals(cycle + Scene.SunsetClouds, (1..7).map(::sceneForLevel))
        assertEquals(Scene.CrystalOrbit, sceneForLevel(334))
        assertEquals(Scene.MidnightCity, sceneForLevel(330))
        assertEquals(Scene.SunsetClouds, sceneForLevel(331))
    }
}
