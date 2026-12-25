package com.dirtyredz.starsling.scores

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.players.PlayerName
import java.util.concurrent.Executor
import java.util.concurrent.Executors

// Saved as soon as a level opens, so quitting mid-run keeps it. Bests are stored separately and stay untouched.
class ReachedLevels(private val read: (String) -> Int, private val write: (String, Int) -> Unit) {
    fun highestStart(player: PlayerName, best: Int) = maxOf(Difficulty.highestStart(best), read(player.key))

    fun record(player: PlayerName, level: Int) {
        if (level > read(player.key)) write(player.key, level)
    }
}

// One thread keeps writes in order and off the frame loop.
private val writer = Executors.newSingleThreadExecutor()

fun ReachedLevels(context: Context) =
    ReachedLevels(context.getSharedPreferences("levels", Context.MODE_PRIVATE), writer)

// commit, not apply: the level must reach disk even if the process is killed next.
@SuppressLint("ApplySharedPref")
internal fun ReachedLevels(preferences: SharedPreferences, disk: Executor) =
    ReachedLevels({ preferences.getInt(it, 1) }) { key, level ->
        disk.execute { preferences.edit().putInt(key, level).commit() }
    }
