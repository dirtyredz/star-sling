package com.dirtyredz.starsling.scores

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.dirtyredz.starsling.players.pictures.PictureChoice
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ScoreUploadTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test
    fun savedScoreIsAcknowledgedOnce() {
        val duration = ShotDriver(ui).earnBest("Ember")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val transport = RecordingTransport()
        val api = transport
        ScoreStore(context, "scores.db").use { store ->
            val saved = store.read().single { it.player.display == "Ember" }
            check(saved.score == 61 && saved.pending && saved.recent && saved.startLevel == 1)
            check(duration >= 5_000 && saved.durationMs == duration)
            refresh(store, api)
            // Other tests may also have earned pending scores in this fixture.
            val posted = transport.posts.single { it.player.display == saved.player.display }
            check(posted.score == saved.score && posted.durationMs == saved.durationMs &&
                posted.startLevel == saved.startLevel)
        }
        ScoreStore(context, "scores.db").use { store ->
            val saved = store.read().single { it.player.display == "Ember" }
            check(!saved.pending && saved.recent && saved.score == 61)
            val first = transport.posts.toList()
            refresh(store, api)
            check(first == transport.posts)
        }
    }

    private fun refresh(store: ScoreStore, api: ScoreApi) = runBlocking {
        withTimeout(10_000) {
            check(ScoreRepository(store, api, BoardNames(store)) {}.refresh() == Sharing.Shared)
        }
    }

    private class RecordingTransport : ScoreApi {
        val posts = mutableListOf<Submission>()
        override fun submit(run: Submission): Acknowledgement {
            posts.add(run)
            return Acknowledgement(run.player, run.score)
        }
        override fun standings() = posts.map { Standing(it.player, it.score) }
        override fun putPicture(choice: PictureChoice) = error("Unexpected picture")
    }
}
