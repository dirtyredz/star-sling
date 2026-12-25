package com.dirtyredz.starsling.settings

import org.junit.Assert.*
import org.junit.Test

class SoundSettingTest {
    private val saved = mutableMapOf<String, Boolean>()
    private fun open(choice: AudioChoice) =
        SoundSetting(choice, { key, default -> saved[key] ?: default }) { key, value -> saved[key] = value }

    @Test fun defaultsAndExistingMute() {
        assertTrue(open(AudioChoice.Sound).enabled)
        assertTrue(open(AudioChoice.Music).enabled)
        saved["sound"] = false
        assertFalse(open(AudioChoice.Sound).enabled)
        assertTrue(open(AudioChoice.Music).enabled)
    }

    @Test fun remembersEveryCombinationIndependently() {
        for (sound in listOf(false, true)) for (music in listOf(false, true)) {
            open(AudioChoice.Sound).enabled = sound
            open(AudioChoice.Music).enabled = music
            assertEquals(sound, open(AudioChoice.Sound).enabled)
            assertEquals(music, open(AudioChoice.Music).enabled)
            assertEquals(mapOf("sound" to sound, "music" to music), saved)
        }
    }
}
