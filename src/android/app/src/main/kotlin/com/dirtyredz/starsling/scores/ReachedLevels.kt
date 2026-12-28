package com.dirtyredz.starsling.scores

import android.annotation.SuppressLint
import android.content.SharedPreferences
import com.dirtyredz.starsling.gameplay.game.Difficulty
import com.dirtyredz.starsling.players.PlayerName
import java.util.logging.Logger

// Saved as soon as a level opens, so quitting mid-run keeps it. Bests are stored separately and stay untouched.
class ReachedLevels(private val read: (String) -> Int, private val write: (String, Int) -> Unit) {
    fun highestStart(player: PlayerName, best: Int) = maxOf(Difficulty.highestStart(best), read(player.key))

    @Synchronized
    fun record(player: PlayerName, level: Int): Boolean {
        if (level <= read(player.key)) return false
        write(player.key, level)
        return true
    }
}

// A synchronous commit, so a newly opened level is normally on disk before it can be played, even if the process is
// killed. A failed commit is retried once; if that fails too, the level may not survive a restart.
// It runs once per cleared level, between shots, on a preferences file holding only these levels.
@SuppressLint("ApplySharedPref")
internal fun ReachedLevels(preferences: SharedPreferences) =
    ReachedLevels({ preferences.getInt(it, 1) }) { key, level ->
        // The failed value stays in memory, so only committing again here can still put it on disk.
        fun save() = preferences.edit().putInt(key, level).commit()
        // java.util.logging reaches logcat and, unlike android.util.Log, also runs in JVM tests.
        if (!save() && !save()) Logger.getLogger("SlingLevels").warning("Reached level $level was not saved")
    }
