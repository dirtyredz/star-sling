package com.dirtyredz.starsling.board

/** A launch from the family board: it ends after three minutes without input. */
class BoardSession private constructor(private val now: () -> Long) {
    private var lastInput = now()

    fun input() {
        lastInput = now()
    }

    fun remainingMs() = (lastInput + IDLE_MS - now()).coerceAtLeast(0)

    companion object {
        const val EXTRA_BOARD_MODE = "com.dirtyredz.starsling.extra.BOARD_MODE"
        const val IDLE_MS = 3 * 60_000L

        /** Null for a normal phone launch. */
        fun open(boardMode: Boolean, now: () -> Long) = if (boardMode) BoardSession(now) else null
    }
}
