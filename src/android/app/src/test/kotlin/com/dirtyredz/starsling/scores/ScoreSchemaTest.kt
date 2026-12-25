package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.createPictures
import org.junit.Assert.*
import org.junit.Test

class ScoreSchemaTest {
    @Test fun everyUpgradeCreatesPicturesAndKeepsScoreHistory() {
        for (from in 0..5) {
            val changes = scoreSchemaChanges(from)
            assertEquals(1, changes.count { it == createPictures })
            assertFalse(changes.any { it.startsWith("DROP TABLE bests") })
            when (from) {
                1, 2 -> assertTrue(changes.any { it.contains("FROM bests WHERE recent = 1") })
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
