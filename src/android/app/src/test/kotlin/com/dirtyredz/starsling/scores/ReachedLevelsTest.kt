package com.dirtyredz.starsling.scores

import android.content.SharedPreferences
import com.dirtyredz.starsling.gameplay.game.RunEngine
import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Proxy

class ReachedLevelsTest {
    private val ava = PlayerName.parse("Ava")!!
    private val saved = mutableMapOf<String, Int>()
    private fun levels() = ReachedLevels({ saved[it] ?: 1 }) { key, level -> saved[key] = level }

    @Test fun aLevelReachedInAnUnfinishedRunCanBeStartedAfterRestart() {
        val levels = levels()
        val run = RunEngine(1) { levels.record(ava, it) }
        run.frame(0)
        run.frame(500_000_000)
        run.fire(0.0, 1)
        run.frame(5_000_000_000)
        assertEquals(2, run.level)
        assertEquals(2, levels().highestStart(PlayerName.parse("AVA")!!, 0))
    }

    @Test fun existingBestsStillUnlockTheirLevels() {
        assertEquals(3, levels().highestStart(ava, 65))
        assertTrue(saved.isEmpty())
        levels().record(ava, 5)
        levels().record(ava, 2)
        assertEquals(5, levels().highestStart(ava, 65))
    }

    // apply() only reaches memory before a kill, so the fake puts nothing on disk until commit().
    @Test fun aReachedLevelIsOnDiskBeforeRecordReturns() {
        val staged = mutableMapOf<String, Int>()
        var committedOn: Thread? = null
        val editor = fake<SharedPreferences.Editor> { self, method, args ->
            when (method) {
                "putInt" -> self.also { staged[args[0] as String] = args[1] as Int }
                "commit" -> true.also {
                    committedOn = Thread.currentThread()
                    saved.putAll(staged)
                }
                "apply" -> Unit
                else -> error(method)
            }
        }
        val preferences = fake<SharedPreferences> { _, method, args ->
            when (method) {
                "getInt" -> saved[args[0]] ?: args[1]
                "edit" -> editor
                else -> error(method)
            }
        }
        ReachedLevels(preferences).record(ava, 2)
        assertSame(Thread.currentThread(), committedOn)
        assertEquals(mapOf(ava.key to 2), saved)
    }

    private inline fun <reified T> fake(crossinline call: (Any, String, Array<out Any?>) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { self, method, args ->
            call(self, method.name, args.orEmpty())
        } as T
}
