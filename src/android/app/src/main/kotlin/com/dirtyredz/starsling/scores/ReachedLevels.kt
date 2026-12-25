package com.dirtyredz.starsling.scores

import android.content.Context
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.players.PlayerName

// Saved as soon as a level opens, so quitting mid-run keeps it. Bests are stored separately and stay untouched.
class ReachedLevels(private val read: (String) -> Int, private val write: (String, Int) -> Unit) {
    fun highestStart(player: PlayerName, best: Int) = maxOf(Difficulty.highestStart(best), read(player.key))

    fun record(player: PlayerName, level: Int) {
        if (level > read(player.key)) write(player.key, level)
    }
}

fun ReachedLevels(context: Context): ReachedLevels {
    val preferences = context.getSharedPreferences("levels", Context.MODE_PRIVATE)
    return ReachedLevels({ preferences.getInt(it, 1) }) { key, level ->
        preferences.edit().putInt(key, level).apply()
    }
}
