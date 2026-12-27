package com.dirtyredz.gameservices.players

import android.database.sqlite.SQLiteOpenHelper

internal const val CREATE_PICTURES = """CREATE TABLE player_pictures (
    canonical TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL,
    picture_id INTEGER NOT NULL CHECK(picture_id BETWEEN 0 AND 17), pending INTEGER NOT NULL)"""

interface PictureCache {
    fun read(): List<PictureChoice>
    fun save(rows: List<PictureChoice>)
}

internal class PictureStore(private val store: SQLiteOpenHelper) : PictureCache {
    override fun read() = store.readableDatabase.rawQuery(
        "SELECT name, picture_id, pending FROM player_pictures",
        null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val player = PlayerName.parse(cursor.getString(0)) ?: continue
                val picture = PlayerPicture.fromId(cursor.getInt(1)) ?: continue
                add(PictureChoice(player, picture, cursor.getInt(2) == 1, cursor.getInt(2) == 2))
            }
        }
    }

    override fun save(rows: List<PictureChoice>) {
        val db = store.writableDatabase
        db.beginTransaction()
        try {
            for (row in rows) {
                db.execSQL(
                    "INSERT OR REPLACE INTO player_pictures VALUES (?,?,?,?)",
                    arrayOf<Any>(
                        row.player.key,
                        row.player.display,
                        row.picture.id,
                        if (row.localOnly) {
                            2
                        } else if (row.pending) {
                            1
                        } else {
                            0
                        }
                    )
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
