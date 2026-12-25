package com.dirtyredz.starsling.players

import com.dirtyredz.starsling.scores.Best
import com.dirtyredz.starsling.scores.ScoreApi
import com.dirtyredz.starsling.scores.ScoreRejected
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PictureRepository(
    private val cache: PictureCache,
    private val display: (Map<String, PlayerPicture>) -> Unit
) {
    private val storage = Mutex()
    private var choices = emptyMap<String, PictureChoice>()

    suspend fun load() = storage.withLock {
        choices = withContext(Dispatchers.IO) { cache.read().associateBy { it.player.key } }
        display(choices.mapValues { it.value.picture })
    }

    private suspend fun save(rows: List<PictureChoice>) {
        if (rows.isEmpty()) return
        withContext(Dispatchers.IO) { cache.save(rows) }
        choices = choices + rows.associateBy { it.player.key }
        display(choices.mapValues { it.value.picture })
    }

    suspend fun choose(player: PlayerName, picture: PlayerPicture) = withContext(NonCancellable) {
        storage.withLock { save(listOf(PictureChoice(player, picture, pending = true))) }
    }

    suspend fun upload(server: ScoreApi): Boolean {
        val pending = storage.withLock { choices.values.filter { it.pending } }
        var accepted = true
        for (row in pending) {
            try {
                withContext(Dispatchers.IO) { server.putPicture(row) }
                storage.withLock {
                    if (choices[row.player.key] == row) save(listOf(row.copy(pending = false)))
                }
            } catch (_: ScoreRejected) {
                accepted = false
            }
        }
        return accepted
    }

    suspend fun merge(rows: List<Best>) = storage.withLock {
        save(rows.mapNotNull { row ->
            val current = choices[row.player.key]
            val picture = row.picture ?: return@mapNotNull null
            if (current?.pending == true || current?.picture == picture) null
            else PictureChoice(row.player, picture, pending = false)
        })
    }
}
