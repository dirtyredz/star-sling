package com.dirtyredz.starsling.settings

import org.junit.Assert.*
import org.junit.Test

class TitleScaleTest {
    @Test fun onlyASlightlyLongTitleShrinksOntoOneLine() {
        assertEquals(1f, titleScale(300, 408), 0f)
        assertEquals(.8f, titleScale(510, 408), 0f)
        assertEquals(1f, titleScale(800, 408), 0f)
    }
}
