package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class ScoreRepositoryTest {
    private val ava = PlayerName.parse("Ava")!!
    private val cache = object : ScoreCache {
        private var rows = emptyList<Best>()
        @Synchronized override fun read() = rows
        @Synchronized override fun update(change: (List<Best>) -> List<Best>): List<Best> {
            rows = change(rows)
            return rows
        }
    }
    private var shown = emptyList<Best>()
    private var post: (Best) -> Best = { it }
    private var family = emptyList<Best>()
    private val server = object : ScoreApi {
        override fun submit(row: Best) = post(row)
        override fun standings() = family
    }
    private fun repository(api: ScoreApi? = server) = ScoreRepository(cache, api) { shown = it }

    @Test fun offlineRestartAndRecovery() = runBlocking {
        val first = repository()
        first.record(ava, 0)
        assertTrue(shown.single().pending)
        first.record(ava, 999)
        first.record(PlayerName.parse("AVA")!!, 35)
        post = { throw IOException() }
        assertEquals(Sharing.Cached, first.refresh())
        val reopened = repository()
        reopened.load()
        assertTrue(shown.single().pending)
        post = { assertEquals(999, it.score); it }
        family = listOf(Best(ava, 12), Best(PlayerName.parse("Kim")!!, 999))
        assertEquals(Sharing.Shared, reopened.refresh())
        assertEquals(listOf(999, 999), shown.map { it.score })
        assertTrue(shown.none { it.pending })
        assertFalse(shown.last().recent)
        reopened.record(ava, 1)
        assertFalse(shown.first().pending)
    }

    @Test fun oldAcknowledgementCannotClearANewerBest() = runBlocking {
        val repo = repository()
        repo.record(ava, 5)
        val started = CompletableDeferred<Unit>()
        val resume = CompletableDeferred<Unit>()
        post = { row ->
            started.complete(Unit)
            runBlocking { withTimeout(5000) { resume.await() } }
            row
        }
        val upload = async { repo.refresh() }
        withTimeout(5000) { started.await() }
        repo.record(ava, 35)
        family = listOf(Best(ava, 6))
        resume.complete(Unit)
        upload.await()
        assertEquals(35, shown.single().score)
        assertTrue(shown.single().pending)
        post = { Best(ava, 42) }
        repo.refresh()
        assertEquals(42, shown.single().score)
        assertFalse(shown.single().pending)
    }

    @Test fun localOnlyThenRejectedAndMismatchedAcknowledgements() = runBlocking {
        val local = repository(null)
        local.record(ava, 3)
        assertEquals(Sharing.Local, local.refresh())
        val repo = repository()
        post = { throw ScoreRejected() }
        assertEquals(Sharing.Rejected, repo.refresh())
        post = { Best(PlayerName.parse("Kim")!!, 90) }
        assertEquals(Sharing.Cached, repo.refresh())
        assertTrue(cache.read().single().pending)
    }
}
