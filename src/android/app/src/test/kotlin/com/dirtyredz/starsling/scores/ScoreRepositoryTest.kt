package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.players.pictures.*
import com.dirtyredz.starsling.store.PlayerInventory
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
    private var nameState = NameState()
    private val nameCache = object : NameCache {
        override fun read() = nameState
        override fun confirm(keys: Collection<String>) {
            val kept = keys.toSet() - nameState.removed
            nameState = nameState.copy(confirmed = nameState.confirmed + kept, unavailable = nameState.unavailable - kept)
        }
        override fun markMissing(keys: Set<String>) {
            nameState = nameState.copy(unavailable = nameState.unavailable + keys)
        }
        override fun discard(key: String) {
            nameState = NameState(nameState.confirmed - key, nameState.removed + key, nameState.unavailable - key)
            cache.update { rows -> rows.filterNot { it.player.key == key } }
            saved.remove(key)
        }
    }
    private var shown = emptyList<Best>()
    private fun ack(run: Submission) = Acknowledgement(run.player, run.score)
    private var post: (Submission) -> Acknowledgement = { ack(it) }
    private var family = emptyList<Best>()
    private var roster = emptyList<Standing>()
    private var familyPicture: PlayerPicture? = null
    private var put: (PictureChoice) -> Unit = { error("Unexpected picture") }
    private val server = object : ScoreApi {
        override fun putPicture(choice: PictureChoice) = put(choice)
        override fun submit(run: Submission) = post(run)
        override fun standings() = family.map { Standing(it.player, it.score, familyPicture) } + roster
    }
    private fun repository(api: ScoreApi? = server) = ScoreRepository(cache, api, nameCache) { shown = it }

    @Test fun olderWorkersStillAcknowledgeScoreAndPictureBeforeProgress() = runBlocking {
        val pictures = PictureRepository(pictureCache) {}
        val gear = com.dirtyredz.starsling.store.PlayerInventory({ null }) { fail() }
        var calls = 0
        val progress = FamilyProgress(ReachedLevels({ 2 }) { _, _ -> fail() }, gear, { true }, {}) { _, _ ->
            assertFalse(cache.read().single().pending)
            assertFalse(saved.getValue(ava.key).pending)
            calls++
            throw ScoreRejected(405)
        }
        val repo = ScoreRepository(cache, server, nameCache, pictures, progress = progress) {}
        post = { run -> family = listOf(Best(run.player, run.score)); ack(run) }
        put = { familyPicture = it.picture }
        repo.record(ava, 0, 500)
        pictures.choose(ava, PlayerPicture.Bee)
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(0, calls)
        assertFalse(cache.read().single().pending)
        assertFalse(saved.getValue(ava.key).pending)
        family = emptyList()
        roster = listOf(Standing(ava, 0, PlayerPicture.Bee, SharedProgress(1, emptySet())))
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(1, calls)
    }

    @Test fun progressNeedsConfirmedDestinationAndRetriesAfterThrottle() = runBlocking {
        val inventory = com.dirtyredz.starsling.store.PlayerInventory({ null }) { fail() }
        var status = 429
        var calls = 0
        val progress = FamilyProgress(ReachedLevels({ 3 }) { _, _ -> fail() }, inventory, { true }, {}) { _, _ ->
            calls++
            throw ScoreRejected(status)
        }
        val repo = ScoreRepository(cache, server, nameCache, progress = progress) {}
        roster = listOf(Standing(ava, null, progress = SharedProgress(1, emptySet())))
        assertEquals(Sharing.Shared, repo.refresh(false))
        assertEquals(0, calls)
        assertEquals(Sharing.Rejected, repo.refresh())
        status = 409
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(2, calls)
        val present = roster
        roster = emptyList()
        assertEquals(Sharing.Removed, repo.refresh { })
        assertEquals(2, calls)
        roster = present
        status = 410
        assertEquals(Sharing.Removed, repo.refresh())
        assertTrue(ava.key in nameState.removed)
    }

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
        assertEquals(Sharing.Cached, ScoreRepository(cache, server, nameCache, local) {}.refresh())
        assertTrue(saved.getValue(ava.key).pending)
        assertTrue(cache.read().isEmpty())

        var visible = emptyMap<String, PlayerPicture>()
        val reopened = PictureRepository(pictureCache) { visible = it }
        reopened.load()
        assertEquals(PlayerPicture.Fox, visible[ava.key])
        val repo = ScoreRepository(cache, server, nameCache, reopened) { shown = it }
        put = { assertEquals(PlayerPicture.Fox, it.picture) }
        post = { error("Picture edit posted a score") }
        assertEquals(Sharing.Shared, repo.refresh { })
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
        val repo = ScoreRepository(cache, server, nameCache, pictures) {}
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
        post = { assertEquals(40, it.score); assertEquals(1998200L, it.durationMs); ack(it) }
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
        post = { sent = it.startLevel; ack(it) }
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
            ack(row)
        }
        val upload = async { repo.refresh() }
        withTimeout(5000) { started.await() }
        repo.record(ava, 25, 70200L)
        family = listOf(Best(ava, 6))
        resume.complete(Unit)
        upload.await()
        assertEquals(25, shown.single().score)
        assertTrue(shown.single().pending)
        post = { Acknowledgement(ava, 70) }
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
        val repo = ScoreRepository(slow, null, nameCache) { shown = it }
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
        post = { Acknowledgement(PlayerName.parse("Kim")!!, 19) }
        assertEquals(Sharing.Cached, repo.refresh())
        assertTrue(cache.read().single().pending)
    }

    @Test fun oneDeviceSharesSeparateBestsForTwoRecentPlayers() = runBlocking {
        val posts = mutableListOf<Pair<String, Int>>()
        post = { posts.add(it.player.key to it.score); ack(it) }
        val repo = repository()
        val kim = PlayerName.parse("Kim")!!
        val remote = Best(PlayerName.parse("Remote")!!, 7)
        cache.update { listOf(remote) }
        repo.record(ava, 22, 5000L)
        repo.record(kim, 0, 3600L)
        repo.record(ava, 3, 4800L)
        family = listOf(Best(ava, 22), Best(kim, 0))
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(listOf("ava" to 22, "kim" to 0), posts)
        assertEquals(listOf(Best(ava, 22, recent = true), Best(kim, 0, recent = true), remote), shown)
    }

    @Test fun terminalResponsesStopBothQueuesButKeepOtherPlayers() = runBlocking {
        for ((code, expected) in listOf(409 to Sharing.Full, 410 to Sharing.Removed, 422 to Sharing.Invalid)) {
            cache.update { emptyList() }
            nameState = NameState()
            saved.clear()
            val pictures = PictureRepository(pictureCache) {}
            val repo = ScoreRepository(cache, server, nameCache, pictures) {}
            val kim = PlayerName.parse("Kim")!!
            var attempts = 0
            repo.record(ava, 20, 3000)
            pictures.choose(ava, PlayerPicture.Fox)
            repo.record(kim, 10, 3500)
            family = listOf(Best(kim, 10))
            post = { if (it.player.key == ava.key) { attempts++; throw ScoreRejected(code) }; ack(it) }
            put = { fail("Picture replayed") }
            assertEquals(expected, repo.refresh())
            assertEquals(Sharing.Shared, repo.refresh())
            assertEquals(1, attempts)
            assertTrue(cache.read().any { it.player == kim })
            if (code == 410) {
                assertEquals(kim.key, cache.read().single().player.key)
            } else {
                val reopened = PictureRepository(pictureCache) {}
                reopened.load()
                assertEquals(Sharing.Shared, ScoreRepository(cache, server, nameCache, reopened) {}.refresh())
                assertEquals(1, attempts)
                assertEquals(20, cache.read().single { it.player == ava }.score)
                assertFalse(cache.read().any { it.pending })
                assertEquals(PlayerPicture.Fox, saved.getValue(ava.key).picture)
                assertFalse(saved.getValue(ava.key).pending)
            }
        }
    }

    @Test fun rejectedPictureSurvivesRemotePictureAndReopen() = runBlocking {
        val pictures = PictureRepository(pictureCache) {}
        pictures.choose(ava, PlayerPicture.DJ)
        family = listOf(Best(ava, 5))
        familyPicture = PlayerPicture.Fox
        put = { throw ScoreRejected(422) }
        assertEquals(Sharing.Invalid, ScoreRepository(cache, server, nameCache, pictures) {}.refresh())
        val reopened = PictureRepository(pictureCache) {}
        reopened.load()
        put = { fail("Rejected edit replayed") }
        assertEquals(Sharing.Shared, ScoreRepository(cache, server, nameCache, reopened) {}.refresh())
        assertEquals(PlayerPicture.DJ, saved.getValue(ava.key).picture)
    }

    @Test fun scoreAccessFailuresReachTheSession() = runBlocking {
        val repo = repository()
        repo.record(ava, 5, 2000)
        for (failure in listOf(DeviceRevoked(), UnknownToken())) {
            post = { throw failure }
            assertEquals(failure.javaClass, runCatching { repo.refresh() }.exceptionOrNull()?.javaClass)
        }
    }

    @Test fun progressGoneDuringPictureSaveClearsPictureAndOwnershipOnReopen() = runBlocking {
        val prefs = mutableMapOf("ava.owned" to "picture.0")
        fun inventory() = PlayerInventory(prefs::get, prefs::putAll)
        val saving = CountDownLatch(1)
        val resumeSave = CountDownLatch(1)
        val pictures = PictureRepository(object : PictureCache by pictureCache {
            override fun save(rows: List<PictureChoice>) {
                saving.countDown()
                check(resumeSave.await(5, TimeUnit.SECONDS))
                pictureCache.save(rows)
            }
        }) {}
        val uploading = CompletableDeferred<Unit>()
        val progress = FamilyProgress(ReachedLevels({ 3 }) { _, _ -> }, inventory(), {
            // The 410 handler checks the active scope immediately before discard.
            if (saving.count == 0L) resumeSave.countDown()
            true
        }, {}) { _, _ ->
            uploading.complete(Unit)
            check(saving.await(5, TimeUnit.SECONDS))
            throw ScoreRejected(410)
        }
        val repo = ScoreRepository(cache, server, nameCache, pictures,
            onDiscard = { prefs.remove("$it.owned") }, progress = progress) {}
        roster = listOf(Standing(ava, null, progress = SharedProgress(1, emptySet())))
        val refresh = async { repo.refresh() }
        withTimeout(5000) { uploading.await() }
        assertTrue(repo.choosePicture(ava, PlayerPicture.Bee) {
            inventory().pictureSaved(ava, PlayerPicture.Fox, PlayerPicture.Bee)
        })
        assertEquals(Sharing.Removed, refresh.await())
        assertFalse(repo.choosePicture(ava, PlayerPicture.Fox) { fail("Removed player acquired a picture") })
        val reopened = PictureRepository(pictureCache) {}
        reopened.load()
        assertTrue(reopened.players.isEmpty())
        assertFalse("Ownership survived removal", prefs.containsKey("ava.owned"))
    }

    @Test fun pictureOnlyRejectionAndTermsGate() = runBlocking {
        val pictures = PictureRepository(pictureCache) {}
        val repo = ScoreRepository(cache, server, nameCache, pictures) {}
        pictures.choose(ava, PlayerPicture.Fox)
        var attempts = 0
        put = { attempts++; throw ScoreRejected(410) }
        assertEquals(Sharing.Shared, repo.refresh(allowUpload = false) { })
        assertEquals(0, attempts)
        assertEquals(Sharing.Removed, repo.refresh { })
        assertEquals(Sharing.Shared, repo.refresh { })
        assertEquals(1, attempts)
    }

    @Test fun rosterSurvivesBothReadsAndFirstZeroBecomesAnEarnedBest() = runBlocking {
        var flags = NameState()
        val names = object : NameCache {
            override fun read() = flags
            override fun confirm(keys: Collection<String>) { flags = flags.copy(confirmed = flags.confirmed + keys) }
            override fun markMissing(keys: Set<String>) = error("Roster player missing")
            override fun discard(key: String) = error("Unexpected discard")
        }
        val pictures = PictureRepository(pictureCache) {}
        var players = emptyList<PlayerName>()
        val repo = ScoreRepository(cache, server, names, pictures, onRoster = { players = it }) { shown = it }
        roster = listOf(Standing(ava, null, PlayerPicture.Bee))
        assertEquals(Sharing.Shared, repo.refresh())
        assertTrue(flags.onBoard(ava.key))
        assertEquals(listOf(ava), players)
        assertTrue(shown.isEmpty())
        assertEquals(PlayerPicture.Bee, saved.getValue(ava.key).picture)
        pictures.choose(ava, PlayerPicture.Fox)
        assertEquals(Sharing.Shared, repo.refresh(allowUpload = false))
        assertTrue(saved.getValue(ava.key).pending)
        assertEquals(PlayerPicture.Fox, saved.getValue(ava.key).picture)
        put = { roster = listOf(Standing(ava, null, it.picture)) }
        assertEquals(Sharing.Shared, repo.refresh())
        assertFalse(saved.getValue(ava.key).pending)
        assertTrue(cache.read().isEmpty())
        repo.record(ava, 0, 3000)
        assertTrue(flags.unscored(players, shown).isEmpty())
        post = {
            family = listOf(Best(it.player, it.score))
            roster = emptyList()
            ack(it)
        }
        assertEquals(Sharing.Shared, repo.refresh())
        assertTrue(players.isEmpty())
        assertEquals(0, shown.single().score)
        assertTrue(shown.single().recent)
        assertFalse(shown.single().pending)
    }

    @Test fun anUnavailableNamePausesBothQueuesUntilItReturns() = runBlocking {
        var flags = NameState(unavailable = setOf(ava.key))
        val names = object : NameCache {
            override fun markMissing(keys: Set<String>) = error("Unexpected missing score")
            override fun read() = flags
            override fun confirm(keys: Collection<String>) { flags = flags.copy(confirmed = keys.toSet()) }
            override fun discard(key: String) = error("Unexpected discard")
        }
        val pictures = PictureRepository(pictureCache) {}
        val repo = ScoreRepository(cache, server, names, pictures) {}
        repo.record(ava, 12, 3000)
        pictures.choose(ava, PlayerPicture.DJ)
        var posts = 0
        post = { posts++; ack(it) }
        put = { posts++ }
        assertFalse(flags.visible(ava.key))
        assertFalse(flags.copy(confirmed = setOf(ava.key)).onBoard(ava.key))
        assertEquals(Sharing.Shared, repo.refresh { })
        assertEquals(0, posts)
        assertTrue(cache.read().single().pending)
        flags = NameState()
        family = listOf(Best(ava, 12))
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(2, posts)
        assertTrue(flags.visible(ava.key))
    }

    @Test fun verifiedUpgradeKeepsRemoteMaximaAndAboveCeilingRuns() = runBlocking {
        val kim = PlayerName.parse("Kim")!!
        val rows = listOf(Best(kim, 10001, recent = true, durationMs = 999999, startLevel = 334),
            Best(ava, 71))
        cache.update { rows }
        val flags = object : NameCache {
            override fun read() = NameState(confirmed = setOf(ava.key))
            override fun confirm(keys: Collection<String>) = Unit
            override fun discard(key: String) = error("Unexpected deletion")
            override fun markMissing(keys: Set<String>) = error("Unexpected missing score")
        }
        family = listOf(Best(ava, 12), Best(kim, 39))
        val repo = ScoreRepository(cache, server, flags) { shown = it }
        assertEquals(Sharing.Shared, repo.refresh())
        assertEquals(rows, shown)
    }

    @Test fun missingScoreSuspendsUploadsWithoutDestroyingTheSavedMaximum() = runBlocking {
        nameState = NameState(confirmed = setOf(ava.key))
        val pictures = PictureRepository(pictureCache) {}
        val repo = ScoreRepository(cache, server, nameCache, pictures) { shown = it }
        repo.record(ava, 40, 3500)
        pictures.choose(ava, PlayerPicture.Fox)
        post = { fail("Removed score uploaded"); ack(it) }
        put = { fail("Removed picture uploaded") }
        assertEquals(Sharing.Cached, repo.refresh())
        val failure = runCatching { repo.refresh { throw DeviceRevoked() } }.exceptionOrNull()
        assertTrue(failure is DeviceRevoked)
        assertEquals(Sharing.Cached, repo.refresh { throw IOException() })
        assertTrue(nameState.visible(ava.key))
        assertEquals(40, cache.read().single().score)
        assertTrue(saved.getValue(ava.key).pending)
        var verified = false
        assertEquals(Sharing.Removed, repo.refresh { verified = true })
        assertTrue(verified)
        assertFalse(nameState.visible(ava.key))
        assertEquals(40, shown.single().score)
        assertTrue(saved.getValue(ava.key).pending)
        family = listOf(Best(ava, 12))
        assertEquals(Sharing.Shared, repo.refresh())
        assertTrue(nameState.visible(ava.key))
        assertEquals(40, shown.single().score)
    }
}
