package com.dirtyredz.starsling.board

/** A launch from the family board: it ends after three minutes without input. */
class BoardSession private constructor(private val now: () -> Long, restored: Long?) {
    // An Activity recreation hands back the running deadline. An expired one counts as a new launch.
    var lastInput = restored?.takeIf { now() - it < IDLE_MS } ?: now()
        private set

    fun input() {
        lastInput = now()
    }

    fun remainingMs() = (lastInput + IDLE_MS - now()).coerceAtLeast(0)

    companion object {
        const val EXTRA_BOARD_MODE = "com.dirtyredz.starsling.extra.BOARD_MODE"
        const val IDLE_MS = 3 * 60_000L

        /** Null for a normal phone launch. */
        fun open(boardMode: Boolean, restored: Long? = null, now: () -> Long) =
            if (boardMode) BoardSession(now, restored) else null
    }
}
