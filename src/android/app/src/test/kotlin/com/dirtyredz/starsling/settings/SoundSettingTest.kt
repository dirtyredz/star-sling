package com.dirtyredz.starsling.settings

import org.junit.Assert.*
import org.junit.Test

class SoundSettingTest {
    @Test fun startsOnAndRemembersTheChoice() {
        val saved = mutableMapOf<String, Boolean>()
        fun open() = SoundSetting({ saved["sound"] ?: true }, { saved["sound"] = it })
        assertTrue(open().enabled)
        open().enabled = false
        assertFalse(open().enabled)
    }
}
