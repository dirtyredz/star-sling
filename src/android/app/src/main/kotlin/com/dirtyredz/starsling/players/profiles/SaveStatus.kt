package com.dirtyredz.starsling.players.profiles

import java.text.DateFormat
import java.util.Date

internal fun lastSaved(seconds: Long): String =
    if (seconds == 0L) "On this phone only"
    else "Last saved " + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(seconds * 1000))

internal fun PersonalPlayer.saveMessage() = when {
    review -> "Review changes in Account · " + lastSaved(saved)
    dirty -> "Waiting to save · " + lastSaved(saved)
    else -> lastSaved(saved)
}
