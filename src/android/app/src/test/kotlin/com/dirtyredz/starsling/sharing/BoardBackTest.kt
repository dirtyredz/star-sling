package com.dirtyredz.starsling.sharing

import org.junit.Assert.assertEquals
import org.junit.Test

class BoardBackTest {
    @Test fun backClosesTheOpenStepBeforeLeavingThePage() {
        assertEquals(BoardBack.CancelLeave, boardBack(leaving = true, removing = false, codeEntry = false))
        assertEquals(BoardBack.CancelRemoval, boardBack(leaving = false, removing = true, codeEntry = false))
        assertEquals(BoardBack.CancelCode, boardBack(leaving = false, removing = false, codeEntry = true))
        assertEquals(BoardBack.ExitPage, boardBack(leaving = false, removing = false, codeEntry = false))
    }
}
