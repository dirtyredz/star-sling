package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.createPictures
import org.junit.Assert.*
import org.junit.Test

class ScoreSchemaTest {
    @Test fun schemaSixReplacesOnlyPicturesAndCopiesPendingEditsBeforeDrop() {
        assertEquals(7, scoreSchema)
        assertTrue(createPictures.contains("picture_id BETWEEN 0 AND 17"))
        assertEquals(listOf(
            "ALTER TABLE player_pictures RENAME TO previous_pictures",
            createPictures,
            """INSERT INTO player_pictures (canonical, name, picture_id, pending)
                SELECT canonical, name, picture_id, pending FROM previous_pictures""",
            "DROP TABLE previous_pictures"
        ), scoreSchemaChanges(6))
    }

    @Test fun everyUpgradeCreatesPicturesAndKeepsScoreHistory() {
        for (from in 0..5) {
            val changes = scoreSchemaChanges(from)
            assertEquals(1, changes.count { it == createPictures })
            assertEquals(from == 1 || from == 2, "DROP TABLE bests" in changes)
            when (from) {
                1, 2 -> {
                    val copy = changes.single { it.contains("FROM bests WHERE recent = 1") }
                    assertTrue(changes.indexOf(copy) < changes.indexOf("DROP TABLE bests"))
                }
                3 -> {
                    val copy = changes.single { it.startsWith("INSERT INTO shot_bests") }
                    assertTrue(copy.contains("SELECT canonical, name, score, pending, recent, durationMs"))
                    assertTrue(copy.contains("ORDER BY rowid"))
                    assertTrue(changes.indexOf(copy) < changes.indexOf("DROP TABLE previous_bests"))
                }
                4 -> assertTrue(changes.single { it.startsWith("ALTER") }.endsWith("startLevel INTEGER NOT NULL DEFAULT 1"))
                5 -> assertEquals(listOf(createPictures), changes)
            }
        }
    }
}
