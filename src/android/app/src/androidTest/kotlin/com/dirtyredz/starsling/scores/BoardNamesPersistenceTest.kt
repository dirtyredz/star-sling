package com.dirtyredz.starsling.scores

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BoardNamesPersistenceTest {
    @Test fun hideAndRestoreSurviveDatabaseReopen() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val player = PlayerName.parse("Mivu")!!
        val file = "visibility-test.db"
        ScoreStore(context, file).use { store ->
            store.update { listOf(Best(player, 42, recent = true)) }
            BoardNames(store).apply {
                confirm(listOf(player.key))
                hide(player.key)
            }
        }
        ScoreStore(context, file).use { store ->
            val names = BoardNames(store)
            val hidden = names.read()
            assertTrue(hidden.canUnhide)
            assertFalse(hidden.reportable(player.key))
            assertTrue(hidden.present(store.read()).isEmpty())
            assertTrue(hidden.recents(store.read(), listOf(player)).isEmpty())
            names.unhideAll()
        }
        ScoreStore(context, file).use { store ->
            val restored = BoardNames(store).read()
            assertTrue(restored.reportable(player.key))
            assertEquals(42, restored.present(store.read()).single().score)
        }
    }
}
