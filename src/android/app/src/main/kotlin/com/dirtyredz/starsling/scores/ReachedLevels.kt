package com.dirtyredz.starsling.scores

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.players.PlayerName

// Saved as soon as a level opens, so quitting mid-run keeps it. Bests are stored separately and stay untouched.
class ReachedLevels(private val read: (String) -> Int, private val write: (String, Int) -> Unit) {
    fun highestStart(player: PlayerName, best: Int) = maxOf(Difficulty.highestStart(best), read(player.key))

    fun record(player: PlayerName, level: Int) {
        if (level > read(player.key)) write(player.key, level)
    }
}

fun ReachedLevels(context: Context, suffix: String = "") = ReachedLevels(context.getSharedPreferences("levels" + suffix, Context.MODE_PRIVATE))

// A synchronous commit, so a newly opened level is on disk before it can be played, even if the process is killed.
// It runs once per cleared level, between shots, on a preferences file holding only these levels.
@SuppressLint("ApplySharedPref")
internal fun ReachedLevels(preferences: SharedPreferences) =
    ReachedLevels({ preferences.getInt(it, 1) }) { key, level -> preferences.edit().putInt(key, level).commit() }
