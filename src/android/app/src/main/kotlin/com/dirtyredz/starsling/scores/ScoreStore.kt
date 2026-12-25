package com.dirtyredz.starsling.scores

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.AtomicFile
import com.dirtyredz.starsling.players.PlayerName
import org.json.JSONArray
import java.io.File

data class Best(val player: PlayerName, val score: Int, val pending: Boolean = false, val recent: Boolean = false,
    val durationMs: Long? = null) {
    val pendingLabel get() = if (durationMs == null) "Match best to share" else "Waiting to share"
    init { require(score in 0..999) }
}

fun List<Best>.record(player: PlayerName, score: Int, durationMs: Long): List<Best> {
    val previous = find { it.player.key == player.key }
    val row = if (previous == null || score > previous.score ||
        (score == previous.score && previous.pending && previous.durationMs == null)) {
        Best(player, score, pending = true, recent = true, durationMs = durationMs)
    } else previous.copy(player = player, recent = true)
    return listOf(row) + filterNot { it.player.key == player.key }
}

fun List<Best>.standings() = sortedWith(compareByDescending<Best> { it.score }.thenBy { it.player.key })
fun List<Best>.rank(best: Int) = count { it.score > best } + 1

interface ScoreCache {
    fun read(): List<Best>
    fun update(change: (List<Best>) -> List<Best>): List<Best>
}

class ScoreStore(private val context: Context) : SQLiteOpenHelper(context, "scores.db", null, 2), ScoreCache {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE bests (
            canonical TEXT UNIQUE NOT NULL, name TEXT NOT NULL, score INTEGER NOT NULL CHECK(score BETWEEN 0 AND 999),
            pending INTEGER NOT NULL, recent INTEGER NOT NULL, durationMs INTEGER)""")
        val legacy = legacyFile()
        if (!legacy.baseFile.exists() && !File(context.filesDir, "bests.json.bak").exists()) return
        val rows = JSONArray(legacy.readFully().decodeToString())
        for (i in 0 until rows.length()) {
            val row = rows.getJSONObject(i)
            db.insertBest(Best(requireNotNull(PlayerName.parse(row.getString("name"))), row.getInt("score"), true, true))
        }
    }

    // Runs only after onCreate has committed.
    override fun onOpen(db: SQLiteDatabase) = legacyFile().delete()

    private fun legacyFile() = AtomicFile(File(context.filesDir, "bests.json"))

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion == 1 && newVersion == 2)
        db.execSQL("ALTER TABLE bests ADD COLUMN durationMs INTEGER")
    }

    private fun SQLiteDatabase.insertBest(row: Best) {
        execSQL("INSERT INTO bests VALUES (?,?,?,?,?,?)", arrayOf<Any?>(
            row.player.key, row.player.display, row.score, if (row.pending) 1 else 0, if (row.recent) 1 else 0, row.durationMs
        ))
    }

    override fun read(): List<Best> = readableDatabase.rawQuery(
        "SELECT name, score, pending, recent, durationMs FROM bests ORDER BY rowid", null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(Best(requireNotNull(PlayerName.parse(cursor.getString(0))),
                cursor.getInt(1), cursor.getInt(2) != 0, cursor.getInt(3) != 0,
                if (cursor.isNull(4)) null else cursor.getLong(4)))
        }
    }

    override fun update(change: (List<Best>) -> List<Best>): List<Best> {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val rows = change(read())
            db.delete("bests", null, null)
            rows.forEach { db.insertBest(it) }
            db.setTransactionSuccessful()
            return rows
        } finally {
            db.endTransaction()
        }
    }
}
