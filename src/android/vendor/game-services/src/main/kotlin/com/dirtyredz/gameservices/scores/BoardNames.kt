package com.dirtyredz.gameservices.scores

import android.database.sqlite.SQLiteDatabase
import com.dirtyredz.gameservices.players.PlayerName

data class NameState(
    val confirmed: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
    val removed: Set<String> = emptySet(),
    val unavailable: Set<String> = emptySet()
) {
    val canUnhide get() = hidden.isNotEmpty()
    fun present(rows: List<Best>) = rows.filter { visible(it.player.key) }
    fun unscored(roster: List<PlayerName>, rows: List<Best>): List<PlayerName> {
        val listed = rows.mapTo(mutableSetOf()) { it.player.key }
        return roster.filter { reportable(it.key) && listed.add(it.key) }
    }
    fun recents(rows: List<Best>, remembered: List<PlayerName>) =
        (present(rows).filter { it.recent }.map { it.player } + remembered.filter { visible(it.key) })
            .distinctBy { it.key }.take(3)
    fun missing(rows: List<Standing>) = confirmed - rows.map { it.player.key }.toSet()
    fun reportable(key: String) = visible(key) && key in confirmed
    fun visible(key: String) = key !in hidden && key !in removed && key !in unavailable
}

interface NameCache {
    fun read(): NameState
    fun confirm(keys: Collection<String>)
    fun markMissing(keys: Set<String>)
    fun discard(key: String)
}

interface BoardFlags : NameCache {
    fun hide(key: String)
    fun unhideAll()
}

internal class BoardNames(private val store: ScoreStore) : BoardFlags {
    override fun read() = store.readableDatabase.rawQuery(
        "SELECT canonical, confirmed, hidden, removed FROM board_names",
        null
    ).use { cursor ->
        val confirmed = mutableSetOf<String>()
        val hidden = mutableSetOf<String>()
        val unavailable = mutableSetOf<String>()
        val removed = mutableSetOf<String>()
        while (cursor.moveToNext()) {
            val key = cursor.getString(0)
            if (cursor.getInt(1) != 0) confirmed.add(key)
            if (cursor.getInt(1) == 2) unavailable.add(key)
            if (cursor.getInt(2) != 0) hidden.add(key)
            if (cursor.getInt(3) != 0) removed.add(key)
        }
        NameState(confirmed, hidden, removed, unavailable)
    }

    private fun transaction(change: SQLiteDatabase.() -> Unit) {
        val db = store.writableDatabase
        db.beginTransaction()
        try {
            db.change()
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun markMissing(keys: Set<String>) = transaction {
        for (key in keys) execSQL("UPDATE board_names SET confirmed=2 WHERE canonical=?", arrayOf(key))
    }

    override fun unhideAll() = transaction { execSQL("UPDATE board_names SET hidden=0") }

    override fun hide(key: String) = transaction {
        execSQL("INSERT OR IGNORE INTO board_names(canonical) VALUES (?)", arrayOf(key))
        execSQL("UPDATE board_names SET hidden=1 WHERE canonical=?", arrayOf(key))
    }

    override fun confirm(keys: Collection<String>) = transaction {
        for (key in keys) {
            execSQL("INSERT OR IGNORE INTO board_names(canonical) VALUES (?)", arrayOf(key))
            execSQL("UPDATE board_names SET confirmed=1 WHERE canonical=? AND removed=0", arrayOf(key))
        }
    }

    override fun discard(key: String) = transaction {
        delete("shot_bests", "canonical=?", arrayOf(key))
        delete("player_pictures", "canonical=?", arrayOf(key))
        store.remembered().filter { it.key == key }.forEach {
            delete("remembered", "name=?", arrayOf(it.display))
        }
        execSQL("INSERT OR REPLACE INTO board_names(canonical,removed) VALUES (?,1)", arrayOf(key))
    }
}
