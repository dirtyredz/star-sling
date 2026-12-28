package com.dirtyredz.starsling.gameplay.play

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyTest {
    @Test
    fun skyRisesThroughFlightWithinTheExtendedLandscape() {
        val height = 1830f
        assertEquals(0f, skyOffset(0L, height), 0f)
        val early = skyOffset(150_000_000L, height)
        val late = skyOffset(4_000_000_000L, height)
        assertTrue(early < 0f && late < early)
        assertEquals(late * 2, skyOffset(4_000_000_000L, height * 2), .001f)
        assertEquals(-183f, skyOffset(Long.MAX_VALUE, height), .001f)
    }
}
