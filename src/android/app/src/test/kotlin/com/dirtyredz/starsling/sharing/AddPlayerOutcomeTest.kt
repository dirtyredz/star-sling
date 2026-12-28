package com.dirtyredz.starsling.sharing

import org.junit.Assert.*
import org.junit.Test

class AddPlayerOutcomeTest {
    @Test fun eachRejectionStatusHasItsOwnFeedback() {
        assertEquals(AddPlayerOutcome.Full, AddPlayerOutcome.rejected(409))
        assertEquals(AddPlayerOutcome.Removed, AddPlayerOutcome.rejected(410))
        assertEquals(AddPlayerOutcome.Refused, AddPlayerOutcome.rejected(422))
        assertEquals(AddPlayerOutcome.TooSoon, AddPlayerOutcome.rejected(429))
        assertEquals(AddPlayerOutcome.Failed, AddPlayerOutcome.rejected(500))
    }
}
