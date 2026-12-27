package com.dirtyredz.gameservices.scores

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.AtomicFile
import com.dirtyredz.gameservices.players.*
import java.io.File
import org.json.JSONArray

internal const val MAX_SHARED_SCORE = 9999

data class Best(
    val player: PlayerName,
    val score: Int,
    val pending: Boolean = false,
    val recent: Boolean = false,
    val durationMs: Long? = null,
    val startLevel: Int = 1
) {
    val pendingLabel get() = "Waiting to share"
    init {
        require(score >= 0)
    }
}

fun List<Best>.record(player: PlayerName, score: Int, durationMs: Long, startLevel: Int = 1): List<Best> {
    val previous = find { it.player.key == player.key }
    val row = if (previous == null || score > previous.score) {
        Best(
            player,
            score,
            pending = score <= MAX_SHARED_SCORE,
            recent = true,
            durationMs = durationMs,
            startLevel = startLevel
        )
    } else {
        previous.copy(player = player, recent = true)
    }
    return listOf(row) + filterNot { it.player.key == player.key }
}

fun List<Best>.standings() = sortedWith(compareByDescending<Best> { it.score }.thenBy { it.player.key })
fun List<Best>.rank(best: Int) = count { it.score > best } + 1

interface ScoreCache {
    fun read(): List<Best>
    fun update(change: (List<Best>) -> List<Best>): List<Best>
}

internal class ScoreStore(private val context: Context, private val file: String) :
    SQLiteOpenHelper(context, file, null, SCORE_SCHEMA),
    ScoreCache {
    override fun onCreate(db: SQLiteDatabase) {
        scoreSchemaChanges(0).forEach { db.execSQL(it) }
        if (file != "scores.db") return
        val legacy = legacyFile()
        if (!legacy.baseFile.exists() && !File(context.filesDir, "bests.json.bak").exists()) return
        val rows = JSONArray(legacy.readFully().decodeToString())
        for (i in 0 until rows.length()) {
            val name = rows.getJSONObject(i).getString("name")
            db.execSQL("INSERT INTO remembered(name) VALUES (?)", arrayOf(name))
        }
    }

    // Runs only after onCreate has committed.
    override fun onOpen(db: SQLiteDatabase) {
        if (file == "scores.db") legacyFile().delete()
    }

    private fun legacyFile() = AtomicFile(File(context.filesDir, "bests.json"))

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(newVersion == SCORE_SCHEMA)
        scoreSchemaChanges(oldVersion).forEach { db.execSQL(it) }
    }

    fun remembered(): List<PlayerName> = readableDatabase.rawQuery(
        "SELECT name FROM remembered ORDER BY rowid",
        null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) PlayerName.parse(cursor.getString(0))?.let { add(it) }
        }
    }

    private fun SQLiteDatabase.insertBest(row: Best) {
        execSQL(
            "INSERT INTO shot_bests VALUES (?,?,?,?,?,?,?)",
            arrayOf<Any?>(
                row.player.key,
                row.player.display,
                row.score,
                if (row.pending) 1 else 0,
                if (row.recent) 1 else 0,
                row.durationMs,
                row.startLevel
            )
        )
    }

    override fun read(): List<Best> = readableDatabase.rawQuery(
        "SELECT name, score, pending, recent, durationMs, startLevel FROM shot_bests ORDER BY rowid",
        null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    Best(
                        requireNotNull(PlayerName.parse(cursor.getString(0))),
                        cursor.getInt(1),
                        cursor.getInt(2) != 0,
                        cursor.getInt(3) != 0,
                        if (cursor.isNull(4)) null else cursor.getLong(4),
                        cursor.getInt(5)
                    )
                )
            }
        }
    }

    override fun update(change: (List<Best>) -> List<Best>): List<Best> {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val rows = change(read())
            db.delete("shot_bests", null, null)
            rows.forEach { db.insertBest(it) }
            db.setTransactionSuccessful()
            return rows
        } finally {
            db.endTransaction()
        }
    }
}
