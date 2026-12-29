package com.dirtyredz.starsling.sharing

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.scores.*
import com.dirtyredz.starsling.store.Inventory
import org.junit.Assert.*
import org.junit.Test

class DeviceImportTest {
    private val state = Installation(false, Membership(9, termsVersion), true, age = DeviceAge.Adult)
    private fun name(text: String) = requireNotNull(PlayerName.parse(text))
    private fun source(text: String): DevicePlayer {
        val player = name(text)
        return DevicePlayer(player, Best(player, 40, recent = true, durationMs = 700, startLevel = 2),
            PlayerPicture.Arcade, 5, Inventory())
    }
    private val family = Standing(name("Cay"), 42, PlayerPicture.Prism)
    private fun review(vararg players: DevicePlayer, installation: Installation = state) =
        DeviceReview(BoardScope(true), installation, players.toList(), mapOf("cay" to family), NameState())

    @Test fun combinedHistoriesKeepBothPortraitsAndTheFallbackWhenNoPictureWasSaved() {
        val first = source("Sam")
        val second = first.copy(picture = PlayerPicture.Bee)
        val combined = first.combine(second)
        assertEquals(first.picture, combined.picture)
        assertTrue(combined.gear.owned.containsAll(setOf("picture.4", "picture.17")))
        val legacy = first.copy(picture = null).combine(second)
        assertEquals(PlayerPicture.Bee, legacy.picture)
        assertTrue("picture.${PlayerPicture.fallback(first.name).id}" in legacy.gear.owned)
    }

    @Test fun legacyOnlyTakesRecentVisibleRowsAndNeverRemotePicturesOrRememberedOnlyPlayers() {
        val recent = requireNotNull(source("David").best)
        val remote = Best(name("Cay"), 99)
        val removed = recent.copy(player = name("Leo"))
        val flags = NameState(removed = setOf("leo"))
        val scores = listOf(recent, remote, removed)
        val extras = listOf(name("Sam"), name("DAVID"))
        assertEquals(listOf(recent.player), deviceNames(true, flags, scores, extras))
        assertEquals(listOf("david", "cay", "sam"), deviceNames(false, flags, scores, extras).map { it.key })
    }

    @Test fun timingSixPreservesCarriedScoresAndRealZeroWithoutManufacturingTiming() {
        val best = requireNotNull(source("Sam").best)
        assertTrue(best.shareable())
        assertTrue(best.copy(score = 0, durationMs = 0, startLevel = 1).shareable())
        assertTrue(best.copy(score = 9999, startLevel = 334).shareable())
        for (bad in listOf(best.copy(durationMs = null), best.copy(score = 29),
            best.copy(score = 60, durationMs = 2499), best.copy(score = 10000), best.copy(startLevel = 335))) {
            assertFalse(bad.shareable())
        }
    }

    @Test fun soloRequiresNameAndExistingSpellingRequiresChoiceUnlessAlreadyMapped() {
        val solo = source("PLAYER")
        val list = review(solo)
        fun resolve(choice: ImportChoice) = list.resolve(mapOf("player" to choice)).single()
        assertFalse(resolve(ImportChoice()).ready)
        assertFalse(resolve(ImportChoice(text = "A")).ready)
        assertFalse(resolve(ImportChoice(text = "CAY")).ready)
        assertEquals("Sam", resolve(ImportChoice(text = "Sam")).destination?.display)
        val combined = resolve(ImportChoice(text = "CAY", combine = true))
        assertSame(family.player, combined.destination)
        assertSame(PlayerPicture.Prism, combined.match?.picture)
        assertEquals(5, combined.source.level)
        val rejoin = review(solo.copy(mapped = name("CAY"))).resolve(emptyMap()).single()
        assertSame(family.player, rejoin.destination)
        assertFalse(review(source("cay")).resolve(emptyMap()).single().ready)
    }

    @Test fun approvedBatchSkipsRefusedRowsAndDoesNotAssignTwoPlayersToOneName() {
        val rows = review(source("David"), source("Jo-Lee"), source("Player"))
            .resolve(mapOf("player" to ImportChoice(text = "DAVID")))
        assertTrue(rows.first().ready)
        assertTrue(rows.drop(1).all { it.skip != null && it.destination == null })
        val original = state.verified(Membership(0, termsVersion))
        assertNotNull(review(source("Shítt"), installation = original).resolve(emptyMap()).single().skip)
    }

    @Test fun unscoredSetupOnlyCreatesNewNamesForAdults() {
        val sam = source("Sam").copy(best = null)
        assertTrue(review(sam).resolve(emptyMap()).single().ready)
        val teen = state.copy(age = DeviceAge.Teen)
        assertNotNull(review(sam, installation = teen).resolve(emptyMap()).single().skip)
        val matched = review(source("Cay").copy(best = null), installation = teen)
            .resolve(mapOf("cay" to ImportChoice(combine = true))).single()
        assertTrue(matched.ready)
        assertNull(matched.source.best)
    }
}
