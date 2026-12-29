package com.dirtyredz.starsling.players.profiles

import com.dirtyredz.starsling.players.PlayerName
import androidx.compose.runtime.*
import com.dirtyredz.gameservices.accounts.AccountRejected
import com.dirtyredz.gameservices.accounts.PlayerSave
import com.dirtyredz.gameservices.accounts.Receipt
import com.dirtyredz.starsling.gameplay.game.Difficulty
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.store.*
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class Progress(
    val label: String,
    val picture: PlayerPicture?,
    val best: Int,
    val reached: Int,
    val owned: Set<String>,
    val background: String?,
    val launcher: String?,
    val balloons: String?
) {
    val level get() = maxOf(reached, Difficulty.highestStart(best))
    val portrait get() = picture ?: PlayerPicture.fallback(requireNotNull(PlayerName.parse(label)))
    val gear get() = Inventory(
        StoreCatalog.backgrounds.find { it.id == background } ?: StoreCatalog.sunset,
        StoreCatalog.launchers.find { it.id == launcher } ?: StoreCatalog.sling,
        StoreCatalog.balloons.find { it.id == balloons } ?: StoreCatalog.smiles, owned,
        StoreCatalog.picture(portrait)
    )

    fun equip(item: Item): Progress {
        val updated = copy(owned = gear.equip(item).owned)
        return when (item) {
            is Item.Picture -> updated.copy(picture = item.picture)
            is Item.Background -> updated.copy(background = item.id)
            is Item.Launcher -> updated.copy(launcher = item.id)
            is Item.Balloons -> updated.copy(balloons = item.id)
        }
    }

    fun combine(other: Progress) = copy(
        best = maxOf(best, other.best), reached = maxOf(level, other.level),
        owned = gear.owned + other.gear.owned
    )

    /** An omitted slot keeps the account's choice, so send the default the player was shown. */
    fun withExplicitGear() = copy(
        background = background ?: gear.background.id,
        launcher = launcher ?: gear.launcher.id,
        balloons = balloons ?: gear.balloons.id
    )

    fun payload(alreadyOwned: Set<String> = emptySet()) = PlayerSave(
        best.coerceAtMost(9999), picture = portrait.id, reachedLevel = level.coerceAtMost(334),
        ownedIds = (gear.owned - alreadyOwned).toList(),
        background = background, launcher = launcher, balloons = balloons
    )
}

internal data class SavedPlayer(val id: String, val revision: Long, val saved: Long, val data: Progress)

internal data class PersonalPlayer(
    val account: String, val localId: String, val profile: String?, val revision: Long,
    val saved: Long, val data: Progress, val version: Long = 0, val queued: Long = 0,
    val review: Boolean = false
) {
    val dirty get() = version != 0L
}

internal data class SavePreview(
    val account: String, val device: Progress, val current: SavedPlayer?, val previous: PersonalPlayer?
) {
    val result = (current?.let { device.combine(it.data) } ?: device).let { merged ->
        previous?.let { merged.combine(it.data) } ?: merged
    }.withExplicitGear()
}

internal data class SaveState(val pending: Boolean, val receipt: Receipt?)

internal interface PlayerAccount {
    val account: String
    suspend fun restore(): List<SavedPlayer>
    suspend fun preview(data: Progress, profile: String?): SavedPlayer?
    suspend fun status(id: String): SaveState
    suspend fun queue(player: PersonalPlayer)
    suspend fun sync(id: String): Receipt
    suspend fun discard(id: String)
}

/** Main-thread snapshots. Only the library owns operation IDs and pending request bodies. */
internal class ProtectedPlayers(
    initial: List<PersonalPlayer>,
    private val remove: (List<String>) -> Unit,
    private val persist: (PersonalPlayer) -> Unit
) {
    private val records = mutableStateMapOf<String, PersonalPlayer>().apply {
        initial.forEach { put(it.localId, it) }
    }
    private val exchange = Mutex()

    fun players(account: String) = records.values.filter { it.account == account }.sortedWith(
        compareBy<PersonalPlayer> { it.profile == null }.thenBy { it.profile }.thenBy { it.localId }
    )

    /** A successful recovery lists every acknowledged profile. Pending new attachments have no profile yet. */
    suspend fun reconcile(api: PlayerAccount, recovered: Set<String>) = exchange.withLock {
        val missing = players(api.account).filter { it.profile != null && it.profile !in recovered }
        for (player in missing) {
            if (api.status(player.localId).pending) api.discard(player.localId)
        }
        if (missing.isNotEmpty()) forget(missing.map { it.localId })
    }

    suspend fun clear(account: String, profile: String?) = exchange.withLock {
        val ids = players(account).filter { profile == null || it.profile == profile }.map { it.localId }
        forget(ids)
    }

    private fun forget(ids: List<String>) {
        remove(ids)
        ids.forEach { records.remove(it) }
    }

    private fun store(player: PersonalPlayer): PersonalPlayer {
        persist(player)
        records[player.localId] = player
        return player
    }

    fun edit(id: String, change: (Progress) -> Progress) {
        // Another window may have deleted this player while its turn was still running.
        val before = records[id] ?: return
        val after = change(before.data)
        if (after != before.data) store(before.copy(data = after, version = before.version + 1))
    }

    fun reached(id: String, level: Int) = edit(id) { it.copy(reached = maxOf(it.reached, level)) }

    fun restore(account: String, profiles: List<SavedPlayer>) {
        for (remote in profiles) {
            val old = find(account, remote.id)
            if (old == null) {
                store(PersonalPlayer(account, UUID.randomUUID().toString(), remote.id,
                    remote.revision, remote.saved, remote.data))
            } else if (!old.dirty && old.revision < remote.revision) {
                val data = remote.data.copy(label = old.data.label).combine(old.data)
                store(old.copy(data = data, revision = remote.revision, saved = remote.saved))
            }
        }
    }

    private fun find(account: String, profile: String) =
        records.values.singleOrNull { it.account == account && it.profile == profile }

    suspend fun preview(api: PlayerAccount, device: Progress, profile: String?): SavePreview = exchange.withLock {
        val previous = profile?.let { find(api.account, it) }
        check(previous == null || !previous.dirty || previous.review && device == previous.data)
        val current = api.preview(device, profile)
        check(current?.id == profile)
        SavePreview(api.account, device, current, previous)
    }

    suspend fun confirm(api: PlayerAccount, preview: SavePreview): PersonalPlayer = exchange.withLock {
        check(api.account == preview.account)
        val remote = preview.current
        val old = preview.previous
        check(remote == null || find(api.account, remote.id) == old)
        if (old?.review == true && api.status(old.localId).pending) api.discard(old.localId)
        // Edits are allowed during a network or credential-store suspension.
        check(old == null || records[old.localId] == old)
        store(PersonalPlayer(api.account, old?.localId ?: UUID.randomUUID().toString(),
            remote?.id, remote?.revision ?: 0, remote?.saved ?: 0, preview.result, version = 1))
    }

    suspend fun synchronize(api: PlayerAccount) = exchange.withLock {
        for (player in players(api.account)) {
            if (!player.dirty || player.review) continue
            try {
                flush(api, player.localId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: AccountRejected) {
                val latest = records.getValue(player.localId)
                if (failure.status == 409 && latest.profile != null) store(latest.copy(review = true))
                else throw failure
            }
        }
    }

    private suspend fun flush(api: PlayerAccount, id: String) {
        while (true) {
            val state = api.status(id)
            val local = records.getValue(id)
            if (!local.dirty) return
            val received = state.receipt?.takeIf { it.revision > local.revision }
            val ack = when {
                state.pending -> api.sync(id)
                received != null -> received
                else -> {
                    // The process can die on either side of queue() or after sync() persisted its receipt.
                    store(local.copy(queued = local.version))
                    api.queue(local)
                    api.sync(id)
                }
            }
            val latest = records.getValue(id)
            check(latest.profile == null || latest.profile == ack.profile)
            val clean = latest.queued == latest.version
            store(latest.copy(profile = ack.profile, revision = ack.revision, saved = ack.saved,
                queued = 0, version = if (clean) 0 else latest.version))
            if (clean) return
        }
    }
}
