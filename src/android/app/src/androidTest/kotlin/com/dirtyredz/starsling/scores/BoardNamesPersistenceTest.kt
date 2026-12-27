package com.dirtyredz.starsling.scores

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BoardNamesPersistenceTest {
    @Test fun aNameHiddenByAnEarlierReleaseShowsAgain() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val player = PlayerName.parse("Mivu")!!
        val file = "visibility-test.db"
        ScoreStore(context, file).use { store ->
            store.update { listOf(Best(player, 42, recent = true)) }
            BoardNames(store).confirm(listOf(player.key))
            store.writableDatabase.execSQL("UPDATE board_names SET hidden=1")
        }
        ScoreStore(context, file).use { store ->
            val names = BoardNames(store).read()
            assertTrue(names.onBoard(player.key))
            assertEquals(42, names.present(store.read()).single().score)
        }
    }
}
