package com.dirtyredz.starsling.board

import org.junit.Assert.*
import org.junit.Test

class BoardSessionTest {
    private var time = 5_000L

    @Test fun phoneLaunchHasNoBoardSession() {
        assertNull(BoardSession.open(false) { time })
        assertNotNull(BoardSession.open(true) { time })
    }

    @Test fun expiresAfterThreeIdleMinutes() {
        val session = requireNotNull(BoardSession.open(true) { time })
        time += 179_999
        assertEquals(1, session.remainingMs())
        time += 1
        assertEquals(0, session.remainingMs())
        time += 60_000
        assertEquals(0, session.remainingMs())
    }

    @Test fun inputRestartsTheCountdown() {
        val session = requireNotNull(BoardSession.open(true) { time })
        time += 170_000
        session.input()
        time += 170_000
        assertEquals(10_000, session.remainingMs())
    }

    @Test fun recreationKeepsTheRunningDeadline() {
        val first = requireNotNull(BoardSession.open(true) { time })
        time += 90_000
        val recreated = requireNotNull(BoardSession.open(true, first.lastInput) { time })
        assertEquals(90_000, recreated.remainingMs())
        time += 90_000
        val expired = requireNotNull(BoardSession.open(true, first.lastInput) { time })
        assertEquals(180_000, expired.remainingMs())
    }
}
