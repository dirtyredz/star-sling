package com.dirtyredz.starsling.players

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

    /** [put] returns false when the server rejects a choice; it stays pending. */
    suspend fun upload(put: (PictureChoice) -> Boolean): Boolean {
        val pending = storage.withLock { choices.values.filter { it.pending } }
        var accepted = true
        for (row in pending) {
            if (!withContext(Dispatchers.IO) { put(row) }) {
                accepted = false
                continue
            }
            storage.withLock {
                if (choices[row.player.key] == row) save(listOf(row.copy(pending = false)))
            }
        }
        return accepted
    }

    suspend fun merge(remote: List<PictureChoice>) = storage.withLock {
        save(remote.filter { row ->
            val current = choices[row.player.key]
            current?.pending != true && current?.picture != row.picture
        })
    }
}
