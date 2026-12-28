package com.dirtyredz.starsling.gameplay.play

import org.junit.Assert.assertEquals
import org.junit.Test

class SlingArtTest {
    @Test fun drawAndReleaseSampleTheCurveEvenOnEarlyShotsAndSkippedFrames() {
        assertEquals(-53f, drawMidpoint(0.0), 0f)
        val early = drawMidpoint(200.0)
        assertEquals(-44.5f, early, 0f)
        assertEquals(early, stringMidpoint(early, 0.0), 0f)
        assertEquals(early, needleLength(early, 0.0) - 145f, 0f)
        assertEquals(-61.75f, stringMidpoint(early, 36.5), 0f)
        assertEquals(103f, needleLength(early, 73.0), 0f)
        val drawn = drawMidpoint(400.0)
        assertEquals(-36f, drawn, 0f)
        assertEquals(drawn, drawMidpoint(800.0), 0f)
        assertEquals(drawn, stringMidpoint(drawn, 0.0), 0f)
        assertEquals(-79f, stringMidpoint(drawn, 73.0), 0f)
        assertEquals(-46f, stringMidpoint(drawn, 166.0), 0f)
        assertEquals(-57f, stringMidpoint(drawn, 249.0), 0f)
        assertEquals(-52f, stringMidpoint(drawn, 340.0), 0f)
        assertEquals(-53f, stringMidpoint(drawn, 450.0), 0f)
        assertEquals(-53f, stringMidpoint(early, 3000.0), 0f)
    }
}
