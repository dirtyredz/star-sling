package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PictureChoice
import com.dirtyredz.starsling.players.PictureRepository
import com.dirtyredz.starsling.players.PlayerName
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class Sharing { Local, Refreshing, Cached, Shared, Rejected }

class ScoreRepository(
    private val cache: ScoreCache,
    private val api: ScoreApi?,
    private val pictures: PictureRepository? = null,
    private val display: (List<Best>) -> Unit
) {
    private val storage = Mutex()
    private val sync = Mutex()
    val connected get() = api != null

    suspend fun load() = storage.withLock {
        display(withContext(Dispatchers.IO) { cache.read() })
    }

    private suspend fun update(change: (List<Best>) -> List<Best>) = storage.withLock {
        display(withContext(Dispatchers.IO) { cache.update(change) })
    }

    // Leaving the activity cancels the caller, so a finished run's save must complete regardless.
    suspend fun record(player: PlayerName, score: Int, durationMs: Long, startLevel: Int = 1) = withContext(NonCancellable) {
        update { it.record(player, score, durationMs, startLevel) }
    }

    private suspend fun merge(remote: List<Best>, snapshot: Boolean = false) = update { current ->
        val rows = current.filter { !snapshot || it.recent || it.pending }.associateByTo(linkedMapOf()) { it.player.key }
        for (row in remote) {
            val old = rows[row.player.key]
            if (old == null || row.score >= old.score) {
                rows[row.player.key] = row.copy(pending = false, recent = old?.recent == true)
            }
        }
        rows.values.toList()
    }

    suspend fun refresh(): Sharing = sync.withLock {
        val server = api ?: return@withLock Sharing.Local
        try {
            val pending = withContext(Dispatchers.IO) { cache.read().filter { it.pending && it.durationMs != null } }
            var rejected = false
            for (row in pending) {
                try {
                    val ack = withContext(Dispatchers.IO) { server.submit(row) }
                    check(ack.player.key == row.player.key && ack.score >= row.score)
                    merge(listOf(ack))
                } catch (_: ScoreRejected) {
                    rejected = true
                }
            }
            val accepted = pictures?.upload { choice ->
                try {
                    server.putPicture(choice)
                    true
                } catch (_: ScoreRejected) {
                    false
                }
            }
            if (accepted == false) rejected = true
            val standings = withContext(Dispatchers.IO) { server.standings() }
            pictures?.merge(standings.mapNotNull { row ->
                row.picture?.let { PictureChoice(row.best.player, it, pending = false) }
            })
            merge(standings.map { it.best }, snapshot = true)
            if (rejected) Sharing.Rejected else Sharing.Shared
        } catch (_: DeviceRevoked) {
            Sharing.Rejected
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: ScoreRejected) {
            Sharing.Rejected
        } catch (_: Exception) {
            Sharing.Cached
        }
    }
}
