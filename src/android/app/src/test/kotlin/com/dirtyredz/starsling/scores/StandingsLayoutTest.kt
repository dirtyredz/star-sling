package com.dirtyredz.starsling.scores

import org.junit.Assert.*
import org.junit.Test

class StandingsLayoutTest {
    @Test fun leaveRoomForNamesBetweenRankAndScore() {
        for (width in listOf(380f, 512f)) {
            val zoom = (width + 32f) / 410f
            assertFalse(stackScore(width, zoom, 1f))
            assertTrue(stackScore(width, zoom, 1.5f))
        }
        assertTrue(stackScore(288f, 1f, 1f))
    }
}
