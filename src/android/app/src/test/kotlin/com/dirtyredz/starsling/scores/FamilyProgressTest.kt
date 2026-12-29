package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.gameplay.game.RunEngine
import com.dirtyredz.starsling.store.PlayerInventory
import com.dirtyredz.starsling.store.StoreCatalog
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class FamilyProgressTest {
    private val ava = requireNotNull(PlayerName.parse("Ava"))
    private val kim = requireNotNull(PlayerName.parse("Kim"))
    private val saved = mutableMapOf<String, String>()
    private val reached = mutableMapOf<String, Int>()
    private val gear = PlayerInventory(saved::get, saved::putAll)
    private val levels = ReachedLevels({ reached[it] ?: 1 }) { key, value -> reached[key] = value }
    private val bay = StoreCatalog.backgrounds.first()
    private val lake = StoreCatalog.backgrounds.last()
    private val empty = SharedProgress(1, emptySet())
    private val rows = listOf(Standing(ava, null, progress = empty), Standing(kim, 0, progress = empty))
    private var active = true
    private fun open(send: (PlayerName, SharedProgress) -> SharedProgress) =
        FamilyProgress(levels, gear, { active }, {}, send)

    @Test fun familyOnlySharesTheOriginalGearAndSkipsPictureOnlyChanges() = runBlocking {
        assertEquals(setOf(
            "background.beacon-bay", "background.windrose-hill", "background.tide-gates",
            "background.comet-ridge", "background.sunset-clouds", "background.glacier-lake",
            "background.peach-canyon", "background.crystal-orbit", "background.aurora-pines",
            "background.midnight-city", "launcher.star-sling", "launcher.sunstrike",
            "launcher.ice-shard", "launcher.moonbeam", "balloon.smiles", "balloon.starburst",
            "balloon.ripples", "balloon.facets"
        ), sharedItems)
        gear.merge(ava, setOf("picture.0", "picture.17"))
        assertFalse(open { _, _ -> error("Unexpected PUT") }.reconcile(rows) { fail() })
    }

    @Test fun quittingAfterClearLeavesAnUploadForReopenWithoutFinishingTheRun() = runBlocking {
        val run = RunEngine(1) { levels.record(ava, it) }
        run.frame(0)
        run.frame(500_000_000)
        run.fire(0.0, 1)
        run.frame(5_000_000_000)
        val reopened = ReachedLevels({ reached[it] ?: 1 }) { key, value -> reached[key] = value }
        val sent = mutableListOf<SharedProgress>()
        val sync = FamilyProgress(reopened, PlayerInventory(saved::get, saved::putAll), { true }, {}) { _, data ->
            sent.add(data)
            data
        }
        sync.reconcile(emptyList()) { fail() }
        assertTrue(sent.isEmpty())
        sync.reconcile(rows) { fail() }
        assertEquals(listOf(SharedProgress(2, emptySet())), sent)
    }

    @Test fun inboundOnlyProgressOpensLevelsAndGearWithoutChangingEquipmentOrEchoing() = runBlocking {
        val remote = rows.last().copy(progress = SharedProgress(7, setOf(bay.id)))
        open { _, _ -> error("Unexpected PUT") }.reconcile(listOf(remote)) { fail() }
        assertEquals(7, levels.highestStart(kim, 0))
        assertSame(StoreCatalog.sunset, gear[kim].background)
        assertTrue(bay.id in gear[kim].owned)
    }

    @Test fun gearAloneUploadsOnceAndLateReplyPreservesNewEquipAndLevel() = runBlocking {
        gear.use(ava, bay)
        val sync = open { player, data ->
            assertSame(ava, player)
            assertEquals(SharedProgress(1, setOf(bay.id)), data)
            gear.use(ava, lake)
            levels.record(ava, 400)
            SharedProgress(5, data.ownedIds + StoreCatalog.balloons.last().id)
        }
        sync.reconcile(rows) { fail() }
        assertSame(lake, gear[ava].background)
        assertEquals(400, levels.highestStart(ava, 0))
        val expected = SharedProgress(334, setOf(bay.id, lake.id, StoreCatalog.balloons.last().id))
        var sent: SharedProgress? = null
        open { _, data -> data.also { sent = it } }.reconcile(rows) { fail() }
        assertEquals(expected, sent)
        val current = listOf(rows.first().copy(progress = expected), rows.last())
        assertFalse(open { _, _ -> error("redundant") }.reconcile(current) { fail() })
    }

    @Test fun unsupportedAndMissingFieldsStopWritesWithoutLosingWork() = runBlocking {
        levels.record(ava, 4)
        gear.use(kim, bay)
        for (status in listOf(404, 405)) {
            var calls = 0
            val sync = open { _, _ -> calls++; throw ScoreRejected(status) }
            sync.reconcile(rows + Standing(kim, 3)) { fail() }
            assertEquals(0, calls)
            sync.reconcile(rows) { fail() }
            assertEquals(1, calls)
            assertEquals(4, reached[ava.key])
            assertTrue(bay.id in gear[kim].owned)
        }
    }

    @Test fun retiredScopeIgnoresLateReply() = runBlocking {
        levels.record(ava, 2)
        open { _, _ -> active = false; SharedProgress(6, setOf(bay.id)) }.reconcile(rows) { fail() }
        assertEquals(2, reached[ava.key])
        assertFalse(bay.id in gear[ava].owned)
    }
}
