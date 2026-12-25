package com.dirtyredz.starsling.scores

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.dirtyredz.starsling.players.PictureChoice
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.play.ShotDriver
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
        val tokens = object : TokenStore { override var token: String? = null }
        val api = DeviceScores(transport, tokens)
        ScoreStore(context).use { store ->
            val saved = store.read().single { it.player.display == "Ember" }
            check(saved.score == 61 && saved.pending && saved.recent && saved.startLevel == 1)
            check(duration >= 5_000 && saved.durationMs == duration)
            refresh(store, api)
            // Other tests may also have earned pending scores in this fixture.
            val posted = transport.posts.single { it.player.display == saved.player.display }
            check(posted.score == saved.score && posted.durationMs == saved.durationMs &&
                posted.startLevel == saved.startLevel)
        }
        ScoreStore(context).use { store ->
            val saved = store.read().single { it.player.display == "Ember" }
            check(!saved.pending && saved.recent && saved.score == 61)
            val first = transport.posts.toList()
            refresh(store, api)
            check(first == transport.posts)
        }
    }

    private fun refresh(store: ScoreStore, api: ScoreApi) = runBlocking {
        withTimeout(10_000) {
            check(ScoreRepository(store, api) {}.refresh() == Sharing.Shared)
        }
    }

    private class RecordingTransport : ScoreTransport {
        val posts = mutableListOf<Best>()
        override fun register() = "fixture"
        override fun submit(token: String, row: Best): Best {
            check(token == "fixture")
            posts.add(row)
            return Best(row.player, row.score)
        }
        override fun standings(token: String) = emptyList<Standing>()
        override fun putPicture(token: String, choice: PictureChoice) = error("Unexpected picture")
    }
}
