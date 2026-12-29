package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PictureChoice
import com.dirtyredz.starsling.players.pictures.PictureRepository
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class Sharing { Local, Refreshing, Cached, Shared, Rejected, Full, Invalid, Removed }

class ScoreRepository(
    private val cache: ScoreCache,
    private val api: ScoreApi?,
    private val names: NameCache,
    private val pictures: PictureRepository? = null,
    private val onNames: (NameState) -> Unit = {},
    private val onDiscard: (String) -> Unit = {},
    private val onRoster: (List<PlayerName>) -> Unit = {},
    private val onStandings: (List<Standing>) -> Unit = {},
    private val progress: FamilyProgress? = null,
    private val display: (List<Best>) -> Unit
) {
    private val storage = Mutex()
    private val sync = Mutex()
    private val discarded = mutableSetOf<String>()

    suspend fun load() = storage.withLock {
        reloadNames()
        display(withContext(Dispatchers.IO) { cache.read() })
    }

    private suspend fun update(change: (List<Best>) -> List<Best>) = storage.withLock {
        display(withContext(Dispatchers.IO) { cache.update(change) })
    }

    // Leaving the activity cancels the caller, so a finished run's save must complete regardless.
    suspend fun record(player: PlayerName, score: Int, durationMs: Long, startLevel: Int = 1) = withContext(NonCancellable) {
        update { if (player.key in discarded) it else it.record(player, score, durationMs, startLevel) }
    }

    private suspend fun merge(remote: List<Best>) = update { current ->
        val rows = current.associateByTo(linkedMapOf()) { it.player.key }
        for (row in remote) {
            val old = rows[row.player.key]
            if (old == null || row.score >= old.score) {
                rows[row.player.key] = row.copy(pending = false, recent = old?.recent == true)
            }
        }
        rows.values.toList()
    }

    private suspend fun reloadNames(): NameState {
        val state = withContext(Dispatchers.IO) { names.read() }
        discarded.addAll(state.removed)
        onNames(state)
        return state
    }

    internal suspend fun choosePicture(player: PlayerName, picture: PlayerPicture, onSaved: () -> Unit) =
        storage.withLock {
            if (player.key in discarded) return@withLock false
            requireNotNull(pictures).choose(player, picture)
            onSaved()
            true
        }

    suspend fun discard(key: String) = storage.withLock {
        discarded.add(key)
        onDiscard(key)
        pictures?.discard(key)
        withContext(Dispatchers.IO) { names.discard(key) }
        reloadNames()
        display(withContext(Dispatchers.IO) { cache.read() })
    }

    private suspend fun reject(key: String, error: ScoreRejected, score: Best? = null, edit: PictureChoice? = null): Sharing {
        if (!error.terminal) throw error
        if (error.status == 410) {
            discard(key)
        } else {
            if (score != null) update { rows ->
                rows.map { if (it == score) it.copy(pending = false) else it }
            }
            if (edit != null) pictures?.reject(edit)
        }
        return when (error.status) {
            409 -> Sharing.Full
            410 -> Sharing.Removed
            else -> Sharing.Invalid
        }
    }

    suspend fun refresh(allowUpload: Boolean = true, verifyEmpty: () -> Unit = { error("Unverified empty standings") }): Sharing = sync.withLock {
        val server = api ?: return@withLock Sharing.Local
        try {
            suspend fun standings() = withContext(Dispatchers.IO) {
                server.standings().also { if (it.isEmpty()) verifyEmpty() }
            }
            var status = Sharing.Shared
            val state = reloadNames()
            val before = if (state.confirmed.isEmpty()) null else standings()
            // Absence suspends uploads. Only removal or 410 deletes saved work.
            val missing = before?.let { state.missing(it) }.orEmpty()
            if (missing.isNotEmpty()) {
                withContext(Dispatchers.IO) { names.markMissing(missing) }
                reloadNames()
                status = Sharing.Removed
            }
            val pending = if (!allowUpload) emptyList() else withContext(Dispatchers.IO) {
                cache.read().filter { it.pending && it.durationMs != null && state.visible(it.player.key) && it.player.key !in missing }
            }
            val queuedPictures = pictures?.pending().orEmpty().associateBy { it.player.key }
            for (row in pending) {
                try {
                    val ack = withContext(Dispatchers.IO) { server.submit(row.submission()) }
                    check(ack.player.key == row.player.key && ack.score >= row.score)
                    withContext(Dispatchers.IO) { names.confirm(listOf(ack.player.key)) }
                    merge(listOf(Best(ack.player, ack.score)))
                } catch (error: ScoreRejected) {
                    status = reject(row.player.key, error, row, queuedPictures[row.player.key])
                }
            }
            val edits = if (allowUpload) pictures?.pending().orEmpty().filterNot {
                !state.visible(it.player.key) || it.player.key in missing
            } else emptyList()
            for (choice in edits) {
                try {
                    withContext(Dispatchers.IO) { server.putPicture(choice) }
                    pictures?.acknowledge(choice)
                } catch (error: ScoreRejected) {
                    status = reject(choice.player.key, error, edit = choice)
                }
            }
            val standings = if (before != null && pending.isEmpty() && edits.isEmpty()) before
                else standings()
            val absent = reloadNames().missing(standings)
            if (absent.isNotEmpty()) {
                withContext(Dispatchers.IO) { names.markMissing(absent) }
                status = Sharing.Removed
            }
            withContext(Dispatchers.IO) { names.confirm(standings.map { it.player.key }) }
            val confirmed = reloadNames()
            pictures?.merge(standings.mapNotNull { row ->
                row.picture?.let { PictureChoice(row.player, it, pending = false) }
            })
            merge(standings.mapNotNull { row -> row.score?.let { Best(row.player, it) } })
            onRoster(standings.filter { it.score == null }.map { it.player })
            val visible = standings.filter { confirmed.onBoard(it.player.key) }
            onStandings(visible)
            if (allowUpload && progress?.reconcile(visible, ::discard) == true) {
                status = Sharing.Removed
            }
            status
        } catch (failure: DeviceRevoked) {
            throw failure
        } catch (failure: UnknownToken) {
            throw failure
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: ScoreRejected) {
            Sharing.Rejected
        } catch (_: Exception) {
            Sharing.Cached
        }
    }
}

private fun Best.submission() = Submission(player, score, requireNotNull(durationMs), startLevel)
