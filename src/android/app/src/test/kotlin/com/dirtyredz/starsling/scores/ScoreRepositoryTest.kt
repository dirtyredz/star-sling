package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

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
    private var familyPicture: PlayerPicture? = null
    private var put: (PictureChoice) -> Unit = { error("Unexpected picture") }
    private val server = object : ScoreApi {
        override fun putPicture(choice: PictureChoice) = put(choice)
        override fun submit(row: Best) = post(row)
        override fun standings() = family.map { Standing(it, familyPicture) }
    }
    private fun repository(api: ScoreApi? = server) = ScoreRepository(cache, api) { shown = it }

    private val saved = mutableMapOf<String, PictureChoice>()
    private val pictureCache = object : PictureCache {
        override fun read() = saved.values.toList()
        override fun save(rows: List<PictureChoice>) {
            rows.forEach { saved[it.player.key] = it }
        }
    }

    @Test fun editWithoutScoreSurvivesRestartAndMergesEvenWithLowerRemoteBest() = runBlocking {
        val local = PictureRepository(pictureCache) {}
        local.choose(ava, PlayerPicture.Fox)
        put = { throw IOException() }
        assertEquals(Sharing.Cached, ScoreRepository(cache, server, local) {}.refresh())
        assertTrue(saved.getValue(ava.key).pending)
        assertTrue(cache.read().isEmpty())

        var visible = emptyMap<String, PlayerPicture>()
        val reopened = PictureRepository(pictureCache) { visible = it }
        reopened.load()
        assertEquals(PlayerPicture.Fox, visible[ava.key])
        val repo = ScoreRepository(cache, server, reopened) { shown = it }
        put = { assertEquals(PlayerPicture.Fox, it.picture) }
        post = { error("Picture edit posted a score") }
        assertEquals(Sharing.Shared, repo.refresh())
        assertFalse(saved.getValue(ava.key).pending)
        assertTrue(shown.isEmpty())
        cache.update { listOf(Best(ava, 40, recent = true)) }
        family = listOf(Best(PlayerName.parse("AVA")!!, 10))
        familyPicture = PlayerPicture.Storm
        put = { error("Replayed acknowledged edit") }
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(40, shown.single().score)
        assertEquals(PlayerPicture.Storm, visible[ava.key])
    }

    @Test fun latePictureAckAndStandingsCannotOverwriteNewerLocalEdit() = runBlocking {
        val pictures = PictureRepository(pictureCache) {}
        val repo = ScoreRepository(cache, server, pictures) {}
        pictures.choose(ava, PlayerPicture.DJ)
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        put = {
            started.complete(Unit)
            runBlocking { withTimeout(5000) { release.await() } }
        }
        family = listOf(Best(ava, 0))
        familyPicture = PlayerPicture.DJ
        val upload = async { repo.refresh() }
        withTimeout(5000) { started.await() }
        pictures.choose(ava, PlayerPicture.Orbit)
        release.complete(Unit)
        upload.await()
        assertEquals(PictureChoice(ava, PlayerPicture.Orbit, true), saved[ava.key])
        put = { assertEquals(PlayerPicture.Orbit, it.picture) }
        familyPicture = PlayerPicture.Orbit
        assertEquals(Sharing.Shared, repo.refresh())
        assertFalse(saved.getValue(ava.key).pending)
    }

    @Test fun offlineRestartAndRecovery() = runBlocking {
        val first = repository()
        first.record(ava, 0, 200L)
        assertTrue(shown.single().pending)
        first.record(ava, 40, 1998200L)
        first.record(PlayerName.parse("AVA")!!, 25, 70200L)
        post = { throw IOException() }
        assertEquals(Sharing.Cached, first.refresh())
        val reopened = repository()
        reopened.load()
        assertTrue(shown.single().pending)
        post = { assertEquals(40, it.score); assertEquals(1998200L, it.durationMs); it }
        family = listOf(Best(ava, 12), Best(PlayerName.parse("Kim")!!, 30))
        assertEquals(Sharing.Shared, reopened.refresh())
        assertEquals(listOf(40, 30), shown.map { it.score })
        assertTrue(shown.none { it.pending })
        assertFalse(shown.last().recent)
        reopened.record(ava, 1, 2200L)
        assertFalse(shown.first().pending)
    }

    @Test fun aPendingUploadKeepsItsStartLevel() = runBlocking {
        val repo = repository()
        repo.record(ava, 40, 900L, startLevel = 2)
        repo.record(ava, 30, 3000L)
        var sent = 0
        post = { sent = it.startLevel; it }
        family = listOf(Best(ava, 40))
        repo.refresh()
        assertEquals(2, sent)
    }

    @Test fun oldAcknowledgementCannotClearANewerBest() = runBlocking {
        val repo = repository()
        repo.record(ava, 5, 10200L)
        val started = CompletableDeferred<Unit>()
        val resume = CompletableDeferred<Unit>()
        post = { row ->
            started.complete(Unit)
            runBlocking { withTimeout(5000) { resume.await() } }
            row
        }
        val upload = async { repo.refresh() }
        withTimeout(5000) { started.await() }
        repo.record(ava, 25, 70200L)
        family = listOf(Best(ava, 6))
        resume.complete(Unit)
        upload.await()
        assertEquals(25, shown.single().score)
        assertTrue(shown.single().pending)
        post = { Best(ava, 70) }
        repo.refresh()
        assertEquals(70, shown.single().score)
        assertFalse(shown.single().pending)
    }

    // A board exit cancels the ViewModel while a finished run may still be queued behind another write.
    @Test fun cancelledRecordStillSavesTheBest() = runBlocking {
        val writing = CountDownLatch(1)
        val release = CountDownLatch(1)
        val slow = object : ScoreCache by cache {
            override fun update(change: (List<Best>) -> List<Best>): List<Best> {
                writing.countDown()
                release.await(5, TimeUnit.SECONDS)
                return cache.update(change)
            }
        }
        val repo = ScoreRepository(slow, null) { shown = it }
        val busy = launch(start = CoroutineStart.UNDISPATCHED) { repo.record(PlayerName.parse("Kim")!!, 1, 2200L) }
        assertTrue(writing.await(5, TimeUnit.SECONDS))
        val save = launch(start = CoroutineStart.UNDISPATCHED) { repo.record(ava, 25, 70200L) }
        save.cancel()
        release.countDown()
        joinAll(busy, save)
        assertEquals(25, cache.read().single { it.player.key == ava.key }.score)
    }

    @Test fun localOnlyThenRejectedAndMismatchedAcknowledgements() = runBlocking {
        val local = repository(null)
        local.record(ava, 3, 6200L)
        assertEquals(Sharing.Local, local.refresh())
        val repo = repository()
        post = { throw ScoreRejected() }
        assertEquals(Sharing.Rejected, repo.refresh())
        post = { Best(PlayerName.parse("Kim")!!, 19) }
        assertEquals(Sharing.Cached, repo.refresh())
        assertTrue(cache.read().single().pending)
    }

    @Test fun registerThenSyncAndRecoverOnlyUnknownTokens() = runBlocking {
        val store = object : TokenStore { override var token: String? = null }
        val calls = mutableListOf<String>()
        var failure: IOException? = null
        val transport = object : ScoreTransport {
            override fun putPicture(token: String, choice: PictureChoice) = error("Unexpected picture")
            var serial = 0
            override fun register(): String {
                calls.add("register")
                serial++
                return "token$serial"
            }
            override fun submit(token: String, row: Best): Best {
                calls.add("post $token " + row.durationMs)
                return Best(row.player, row.score)
            }
            override fun standings(token: String): List<Standing> {
                calls.add("read $token")
                if (token == "token1") throw UnknownToken()
                failure?.let { throw it }
                return listOf(Standing(Best(ava, 7)))
            }
        }
        val first = repository(DeviceScores(transport, store))
        first.record(ava, 5, 11000L)
        assertEquals(Sharing.Shared, first.refresh())
        assertEquals(listOf("register", "post token1 11000", "read token1", "register", "read token2"), calls)
        assertEquals(7, shown.single().score)
        assertFalse(shown.single().pending)

        val reopened = repository(DeviceScores(transport, store))
        calls.clear()
        failure = DeviceRevoked()
        assertEquals(Sharing.Rejected, reopened.refresh())
        assertEquals(listOf("read token2"), calls)
        calls.clear()
        failure = UnknownToken()
        assertEquals(Sharing.Cached, reopened.refresh())
        assertEquals(listOf("read token2", "register", "read token3"), calls)
    }

    @Test fun oneDeviceSharesSeparateBestsForTwoRecentPlayers() = runBlocking {
        val store = object : TokenStore { override var token: String? = null }
        val posts = mutableListOf<Pair<String, Int>>()
        val transport = object : ScoreTransport {
            override fun putPicture(token: String, choice: PictureChoice) = error("Unexpected picture")
            override fun register() = "board"
            override fun submit(token: String, row: Best): Best {
                assertEquals("board", token)
                posts.add(row.player.key to row.score)
                return Best(row.player, row.score)
            }
            override fun standings(token: String) = emptyList<Standing>()
        }
        val repo = repository(DeviceScores(transport, store))
        val kim = PlayerName.parse("Kim")!!
        cache.update { listOf(Best(PlayerName.parse("Remote")!!, 7)) }
        repo.record(ava, 22, 5000L)
        repo.record(kim, 0, 3600L)
        repo.record(ava, 3, 4800L)
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(listOf("ava" to 22, "kim" to 0), posts)
        assertEquals(listOf(Best(ava, 22, recent = true), Best(kim, 0, recent = true)), shown)
        assertEquals("board", store.token)
    }
}
