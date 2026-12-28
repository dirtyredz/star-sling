package com.dirtyredz.starsling.sharing

/** How an adult's request to add a family player ended. */
enum class AddPlayerOutcome {
    Saved, NameNotAllowed, Full, Removed, Refused, TooSoon, Failed, Offline;

    companion object {
        fun rejected(status: Int) = when (status) {
            409 -> Full
            410 -> Removed
            422 -> Refused
            429 -> TooSoon
            else -> Failed
        }
    }
}
