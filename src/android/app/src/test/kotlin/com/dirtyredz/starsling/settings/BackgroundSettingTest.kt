package com.dirtyredz.starsling.settings

import com.dirtyredz.starsling.play.Scene
import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.assertEquals
import org.junit.Test

class BackgroundSettingTest {
    @Test
    fun sceneNamesSurviveReopeningPerCanonicalPlayer() {
        val saved = mutableMapOf<String, String>()
        fun reopen() = BackgroundSetting(saved::get) { key, value -> saved[key] = value }
        val ava = requireNotNull(PlayerName.parse("Ava"))
        val same = requireNotNull(PlayerName.parse(" AVA "))
        val leo = requireNotNull(PlayerName.parse("Leo"))
        val setting = reopen()
        assertEquals(Scene.SunsetClouds, setting[ava])
        setting[leo] = Scene.GlacierLake
        for (scene in Scene.entries) {
            setting[ava] = scene
            assertEquals(scene.name, saved["ava"])
            assertEquals(scene, reopen()[same])
            assertEquals(Scene.GlacierLake, reopen()[leo])
        }
        saved["ava"] = "Unknown"
        assertEquals(Scene.SunsetClouds, reopen()[ava])
    }
}
