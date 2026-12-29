package com.dirtyredz.starsling.session

import android.content.Context
import com.dirtyredz.starsling.players.pictures.PictureStore
import com.dirtyredz.starsling.players.profiles.PhonePlayerSettings
import com.dirtyredz.starsling.scores.BoardNames
import com.dirtyredz.starsling.scores.ReachedLevels
import com.dirtyredz.starsling.scores.ScoreStore
import com.dirtyredz.starsling.sharing.Installation
import com.dirtyredz.starsling.store.PlayerInventory

internal data class BoardFiles(val database: String, val levels: String, val backgrounds: String) {
    /** The database must be closed. */
    fun delete(context: Context) {
        check(context.deleteDatabase(database) || !context.getDatabasePath(database).exists())
        for (name in listOf(levels, backgrounds)) {
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }
}

internal val Installation.files get() =
    BoardFiles(database, "levels$preferenceSuffix", "backgrounds$preferenceSuffix")

/** Leaving a board deletes its disposable cache. Device play and the original history are kept. */
internal fun Installation.filesRetiredBy(next: Installation) =
    files.takeIf { active != null && next.membership.board != active && database != "scores.db" }

/** Deletes the files a move to [next] retires and forgets their primary player. Their database must be closed. */
internal fun Installation.retireFor(
    next: Installation, phoneSettings: PhonePlayerSettings, delete: (BoardFiles) -> Unit
) {
    filesRetiredBy(next)?.let {
        delete(it)
        phoneSettings.clear(preferenceSuffix)
    }
}

/** One BoardScope's database and preferences. */
internal class BoardStorage(context: Context, files: BoardFiles) {
    val scores = ScoreStore(context, files.database)
    val names = BoardNames(scores)
    val pictures = PictureStore(scores)
    private val levelPrefs = context.getSharedPreferences(files.levels, Context.MODE_PRIVATE)
    private val gearPrefs = context.getSharedPreferences(files.backgrounds, Context.MODE_PRIVATE)
    val levels = ReachedLevels(levelPrefs)
    val inventory = PlayerInventory(gearPrefs)
    val progressKeys get() = levelPrefs.all.keys + gearPrefs.all.keys.map { it.substringBefore('.') }

    fun discardProgress(key: String) {
        levelPrefs.edit().remove(key).apply()
        gearPrefs.edit().remove(key).remove("$key.launcher").remove("$key.balloons").remove("$key.owned").apply()
    }

    fun close() = scores.close()
}
