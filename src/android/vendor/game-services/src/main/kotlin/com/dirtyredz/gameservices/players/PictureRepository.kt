package com.dirtyredz.gameservices.players

import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class PictureRepository(
    private val cache: PictureCache,
    private val display: (Map<String, PlayerPicture>) -> Unit
) {
    private val storage = Mutex()
    private var choices = emptyMap<String, PictureChoice>()
    private val discarded = mutableSetOf<String>()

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
        storage.withLock {
            if (player.key !in discarded) save(listOf(PictureChoice(player, picture, pending = true)))
        }
    }

    suspend fun discard(key: String) = storage.withLock {
        discarded.add(key)
        choices = choices - key
        display(choices.mapValues { it.value.picture })
    }

    suspend fun pending() = storage.withLock { choices.values.filter { it.pending } }

    suspend fun reject(row: PictureChoice) = storage.withLock {
        if (choices[row.player.key] == row) save(listOf(row.copy(pending = false, localOnly = true)))
    }

    suspend fun acknowledge(row: PictureChoice) = storage.withLock {
        if (choices[row.player.key] == row) save(listOf(row.copy(pending = false)))
    }

    suspend fun merge(remote: List<PictureChoice>) = storage.withLock {
        save(
            remote.filter { row ->
                val current = choices[row.player.key]
                row.player.key !in discarded && current?.pending != true && current?.localOnly != true &&
                    current?.picture != row.picture
            }
        )
    }
}
