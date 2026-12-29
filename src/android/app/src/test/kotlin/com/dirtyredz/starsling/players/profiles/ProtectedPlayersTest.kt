package com.dirtyredz.starsling.players.profiles

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.gameservices.accounts.AccountRejected
import com.dirtyredz.gameservices.accounts.Receipt
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.store.StoreCatalog
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ProtectedPlayersTest {
    private val device = Progress("Zavi", PlayerPicture.DJ, 134, 5, setOf("local"),
        StoreCatalog.sunset.id, StoreCatalog.launchers[1].id, StoreCatalog.smiles.id)
    private val remote = SavedPlayer("a", 2, 100, device.copy(best = 165, picture = null,
        owned = setOf("future"), launcher = StoreCatalog.sling.id))
    private val disk = mutableMapOf<String, PersonalPlayer>()
    private fun reopen() = ProtectedPlayers(disk.values.toList(), { ids -> ids.forEach { disk.remove(it) } }) { disk[it.localId] = it }
    private val players = reopen()
    private val api = Fake()

    @Test fun personalPictureKeepsTheOldPortraitAndSendsOnlyNewOwnership() {
        val bee = StoreCatalog.picture(PlayerPicture.Bee)
        val updated = device.equip(bee)
        assertEquals(PlayerPicture.Bee, updated.picture)
        assertTrue(updated.owned.containsAll(setOf("local", "picture.2", "picture.17")))
        assertEquals(device.gear.selected, updated.gear.selected)
        val payload = updated.payload(device.gear.owned)
        assertEquals(17, payload.picture)
        assertEquals(listOf("picture.17"), payload.ownedIds)
        val merged = updated.combine(remote.data)
        assertEquals(PlayerPicture.Bee, merged.picture)
        assertTrue(StoreCatalog.picture(remote.data.portrait).id in merged.owned)
    }

    @Test fun recoveryDiscardsOnlyMissingAcknowledgedProfilesBeforeSync() = runBlocking {
        players.restore(api.account, api.restore())
        val id = players.players(api.account).single { it.profile == "a" }.localId
        players.reached(id, 10)
        api.lose = true
        assertTrue(runCatching { players.synchronize(api) }.isFailure)
        players.reconcile(api, setOf("a", "b", "c"))
        assertTrue(api.pending)
        val new = players.confirm(api, players.preview(api, device, null))
        players.reconcile(api, setOf("b", "c"))
        assertFalse(api.pending)
        assertFalse(id in disk)
        assertEquals(new, disk[new.localId])
        assertEquals(3, reopen().players(api.account).size)
    }

    @Test fun confirmedDeletionIsDurableAndScopedEvenWithUnsentChanges() = runBlocking {
        players.restore(api.account, api.restore())
        players.restore("another", listOf(remote))
        val id = players.players(api.account).single { it.profile == "a" }.localId
        players.edit(id) { it.copy(best = 500) }
        players.clear(api.account, "a")
        assertFalse(id in disk)
        assertEquals(2, reopen().players(api.account).size)
        players.confirm(api, players.preview(api, device, null))
        players.clear(api.account, null)
        assertTrue(reopen().players(api.account).isEmpty())
        assertEquals(1, reopen().players("another").size)
    }

    @Test fun lateTurnWritesForADeletedPlayerAreDropped() = runBlocking {
        players.restore(api.account, listOf(remote))
        val id = disk.keys.single()
        players.clear(api.account, "a")
        players.reached(id, 10)
        players.edit(id) { it.copy(best = 500) }
        players.edit(id) { it.equip(StoreCatalog.sling) }
        assertFalse(id in disk)
        assertTrue(players.players(api.account).isEmpty())
    }

    @Test fun equippingWritesOnlyItsSlotAndReselectionFillsAnUnsetOne() {
        val fresh = device.copy(owned = emptySet(), background = null, launcher = "future", balloons = null)
        val starburst = fresh.equip(StoreCatalog.balloons[1])
        assertEquals(fresh.copy(balloons = StoreCatalog.balloons[1].id, owned = starburst.owned), starburst)
        assertTrue(StoreCatalog.balloons[1].id in starburst.owned)
        assertEquals(StoreCatalog.sunset.id, fresh.equip(StoreCatalog.sunset).background)
        assertEquals(StoreCatalog.sling.id, fresh.equip(StoreCatalog.sling).launcher)
    }

    @Test fun previewDoesNotAttachAndOnlyExplicitTargetCombines() = runBlocking {
        val preview = players.preview(api, device, "a")
        assertTrue(disk.isEmpty())
        assertTrue(api.queued.isEmpty())
        val combined = players.confirm(api, preview)
        assertEquals(165, combined.data.best)
        assertEquals(6, combined.data.level)
        assertEquals(PlayerPicture.DJ, combined.data.picture)
        assertEquals(device.launcher, combined.data.launcher)
        assertTrue(combined.data.owned.containsAll(setOf("future", "local")))
        val separate = players.confirm(api, players.preview(api, device, null))
        assertNull(separate.profile)
        assertNotEquals(separate.localId, combined.localId)
        assertEquals(134, separate.data.best)
        assertNull(separate.data.payload().name)
        assertTrue(api.queued.isEmpty())
    }

    @Test fun restoresEveryProfileByAccountAndIdWithFallbackAndNoNameCollision() = runBlocking {
        players.restore(api.account, api.restore())
        players.restore("another", listOf(remote))
        val all = reopen().players(api.account)
        assertEquals(3, all.size)
        assertEquals(4, disk.size)
        val first = all.single { it.profile == "a" }
        assertEquals(PlayerPicture.fallback(PlayerName.parse("Zavi")!!), first.data.portrait)
        players.edit(first.localId) { it.copy(picture = PlayerPicture.Bee) }
        players.restore(api.account, listOf(remote.copy(revision = 3)))
        assertEquals(PlayerPicture.Bee, disk.getValue(first.localId).data.picture)
        assertEquals(1, disk.values.count { it.dirty })
        assertEquals(1, players.players("another").size)
    }

    @Test fun levelPersistsBeforeAnyRequestAndExcessRemainsLocal() = runBlocking {
        players.restore(api.account, listOf(remote))
        val id = disk.keys.single()
        players.reached(id, 360)
        assertEquals(360, reopen().players(api.account).single().data.level)
        assertTrue(api.queued.isEmpty())
        players.edit(id) { it.copy(best = 10500) }
        players.synchronize(api)
        val sent = api.queued.single().data.payload()
        assertEquals(334, sent.reachedLevel)
        assertEquals(9999, sent.best)
        players.restore(api.account, listOf(remote.copy(revision = 5)))
        assertEquals(10500, disk.getValue(id).data.best)
        assertEquals(360, disk.getValue(id).data.level)
    }

    @Test fun lostAttachRetriesOriginalOperationThenSendsNewerEquipmentAndPicture() = runBlocking {
        val id = players.confirm(api, players.preview(api, device, null)).localId
        api.lose = true
        try {
            players.synchronize(api)
            fail("Missing simulated timeout")
        } catch (_: IOException) {
            assertTrue(api.pending)
        }
        val restarted = reopen()
        restarted.edit(id) { it.equip(StoreCatalog.balloons[1]).copy(picture = PlayerPicture.Bee) }
        restarted.synchronize(api)
        assertEquals(listOf(null, "created"), api.queued.map { it.profile })
        assertEquals(3, api.requests)
        val last = api.queued.last().data
        assertEquals(PlayerPicture.Bee, last.picture)
        assertEquals(StoreCatalog.balloons[1].id, last.balloons)
        assertEquals(device.best, last.best)
        assertFalse(disk.getValue(id).dirty)
    }

    @Test fun receiptPersistedBeforeCrashDoesNotDuplicateAttachment() = runBlocking {
        val id = players.confirm(api, players.preview(api, device, null)).localId
        api.lose = true
        runCatching { players.synchronize(api) }
        api.sync(id)
        reopen().synchronize(api)
        assertEquals("created", disk.getValue(id).profile)
        assertEquals(1, api.queued.size)
        assertFalse(disk.getValue(id).dirty)
    }

    @Test fun conflictWaitsForNewPreviewAndConfirmation() = runBlocking {
        players.restore(api.account, listOf(remote))
        val id = disk.keys.single()
        players.reached(id, 9)
        api.conflict = true
        players.synchronize(api)
        players.synchronize(api)
        assertTrue(disk.getValue(id).review)
        assertEquals(1, api.requests)
        api.current = remote.copy(revision = 7, data = remote.data.copy(best = 220))
        val updated = players.preview(api, disk.getValue(id).data, "a")
        assertTrue(api.pending)
        players.confirm(api, updated)
        assertFalse(api.pending)
        players.synchronize(api)
        assertEquals(8L, disk.getValue(id).revision)
        assertEquals(220, disk.getValue(id).data.best)
        assertEquals(9, disk.getValue(id).data.level)
    }

    @Test fun editDuringDiscardInvalidatesPreviewWithoutLosingChanges() = runBlocking {
        players.restore(api.account, listOf(remote))
        val id = disk.keys.single()
        players.reached(id, 9)
        api.conflict = true
        players.synchronize(api)
        val preview = players.preview(api, disk.getValue(id).data, "a")
        api.onDiscard = { players.edit(id) { it.copy(picture = PlayerPicture.Shark) } }
        assertTrue(runCatching { players.confirm(api, preview) }.isFailure)
        assertEquals(PlayerPicture.Shark, disk.getValue(id).data.picture)
        assertTrue(disk.getValue(id).review)
    }

    @Test fun editDuringRequestIsResnapshottedBeforeLeavingSync() = runBlocking {
        val id = players.confirm(api, players.preview(api, device, null)).localId
        api.onSync = { players.reached(id, 10) }
        players.synchronize(api)
        assertEquals(listOf(5, 10), api.queued.map { it.data.level })
        assertFalse(disk.getValue(id).dirty)
    }

    @Test fun confirmedDefaultReplacesEquipmentChosenOnAnotherDevice() = runBlocking {
        val unset = remote.copy(data = remote.data.copy(launcher = null))
        players.restore(api.account, listOf(unset))
        val id = disk.keys.single()
        players.reached(id, 9)
        val other = unset.copy(revision = 7, data = unset.data.copy(launcher = StoreCatalog.launchers[1].id))
        api.current = other
        api.conflict = true
        players.synchronize(api)
        val preview = players.preview(api, disk.getValue(id).data, "a")
        assertEquals(StoreCatalog.sling, preview.result.gear.launcher)
        players.confirm(api, preview)
        players.synchronize(api)
        val sent = api.queued.last().data.payload()
        val saved = other.copy(revision = 8, data = other.data.copy(launcher = sent.launcher ?: other.data.launcher))
        val fresh = ProtectedPlayers(emptyList(), {}) {}
        fresh.restore(api.account, listOf(saved))
        assertEquals(StoreCatalog.sling, fresh.players(api.account).single().data.gear.launcher)
    }

    private inner class Fake : PlayerAccount {
        override val account = "account"
        var current = remote
        var lose = false
        var conflict = false
        var pending = false
        var requests = 0
        var onDiscard: () -> Unit = {}
        var onSync: () -> Unit = {}
        var ack: Receipt? = null
        val queued = mutableListOf<PersonalPlayer>()
        override suspend fun restore() = listOf(current, current.copy(id = "b"), current.copy(id = "c"))
        override suspend fun preview(data: Progress, profile: String?) = current.takeIf { it.id == profile }
        override suspend fun status(id: String) = SaveState(pending, ack)
        override suspend fun discard(id: String) {
            pending = false
            onDiscard()
        }
        override suspend fun queue(player: PersonalPlayer) {
            check(!pending)
            pending = true
            queued.add(player)
        }
        override suspend fun sync(id: String): Receipt {
            check(pending)
            requests++
            onSync()
            if (lose) {
                lose = false
                throw IOException("lost")
            }
            if (conflict) {
                conflict = false
                throw AccountRejected(409)
            }
            pending = false
            val player = queued.last()
            return Receipt("op${queued.size}", player.profile ?: "created", player.revision + 1, 200)
                .also { ack = it }
        }
    }
}
