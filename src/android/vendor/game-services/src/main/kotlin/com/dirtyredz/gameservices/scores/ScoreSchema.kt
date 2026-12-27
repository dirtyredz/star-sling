package com.dirtyredz.gameservices.scores

import com.dirtyredz.gameservices.players.CREATE_PICTURES

private const val CREATE_BESTS = """CREATE TABLE shot_bests (
            canonical TEXT UNIQUE NOT NULL, name TEXT NOT NULL, score INTEGER NOT NULL CHECK(score >= 0),
            pending INTEGER NOT NULL, recent INTEGER NOT NULL, durationMs INTEGER,
            startLevel INTEGER NOT NULL DEFAULT 1)"""
private const val CREATE_REMEMBERED = "CREATE TABLE remembered (name TEXT NOT NULL)"

internal const val SCORE_SCHEMA = 8

internal fun scoreSchemaChanges(from: Int): List<String> = buildList {
    require(from in 0 until SCORE_SCHEMA)
    add(
        """CREATE TABLE board_names (
        canonical TEXT PRIMARY KEY NOT NULL, confirmed INTEGER DEFAULT 0,
        hidden INTEGER DEFAULT 0, removed INTEGER DEFAULT 0)"""
    )
    if (from == 6) add("ALTER TABLE player_pictures RENAME TO previous_pictures")
    if (from < 7) add(CREATE_PICTURES)
    when (from) {
        0, 1, 2 -> {
            add(CREATE_REMEMBERED)
            add(CREATE_BESTS)
            // Retired totals and pending flags are dropped, never uploaded as shot scores.
            if (from != 0) {
                add("INSERT INTO remembered SELECT name FROM bests WHERE recent = 1 ORDER BY rowid")
                add("DROP TABLE bests")
            }
        }

        3 -> {
            add("ALTER TABLE shot_bests RENAME TO previous_bests")
            add(CREATE_BESTS)
            add(
                """INSERT INTO shot_bests (canonical, name, score, pending, recent, durationMs)
                SELECT canonical, name, score, pending, recent, durationMs
                FROM previous_bests ORDER BY rowid"""
            )
            add("DROP TABLE previous_bests")
        }

        4 -> add("ALTER TABLE shot_bests ADD COLUMN startLevel INTEGER NOT NULL DEFAULT 1")

        5, 7 -> Unit

        6 -> {
            add(
                """INSERT INTO player_pictures (canonical, name, picture_id, pending)
                SELECT canonical, name, picture_id, pending FROM previous_pictures"""
            )
            add("DROP TABLE previous_pictures")
        }
    }
    if (from >= 3) {
        add(
            """INSERT INTO board_names (canonical, confirmed)
        SELECT canonical, 1 FROM shot_bests WHERE pending=0 AND score <= 9999"""
        )
    }
}
