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
        val preferences = FakePreferences()
        ReachedLevels(preferences.open()).record(ava, 2)
        assertSame(Thread.currentThread(), preferences.committedOn)
        assertEquals(1, preferences.attempts)
        assertEquals(mapOf(ava.key to 2), preferences.disk)
    }

    @Test fun aTransientCommitFailureStillPersistsTheReachedLevel() {
        val preferences = FakePreferences(false, true)
        ReachedLevels(preferences.open()).record(ava, 2)
        assertEquals(2, ReachedLevels(preferences.reopen()).highestStart(ava, 0))
        assertEquals(2, preferences.attempts)
    }

    @Test fun aPersistentCommitFailureGivesUpAfterTwoAttemptsWithoutThrowing() {
        val preferences = FakePreferences(false, false)
        val levels = ReachedLevels(preferences.open())
        levels.record(ava, 2)
        assertEquals(2, preferences.attempts)
        assertEquals(2, levels.highestStart(ava, 0))
        assertTrue(preferences.disk.isEmpty())
    }

    // As on Android, commit() updates memory even when the disk write fails, and only disk survives a restart.
    private inner class FakePreferences(vararg results: Boolean) {
        private val results = ArrayDeque(results.toList())
        private val memory = mutableMapOf<String, Int>()
        val disk = mutableMapOf<String, Int>()
        var attempts = 0
        var committedOn: Thread? = null

        fun open(): SharedPreferences = preferences(memory)

        fun reopen(): SharedPreferences = preferences(disk.toMutableMap())

        private fun preferences(values: MutableMap<String, Int>) = fake<SharedPreferences> { _, method, args ->
            when (method) {
                "getInt" -> values[args[0]] ?: args[1]
                "edit" -> editor()
                else -> error(method)
            }
        }

        private fun editor(): SharedPreferences.Editor {
            val staged = mutableMapOf<String, Int>()
            return fake { self, method, args ->
                when (method) {
                    "putInt" -> self.also { staged[args[0] as String] = args[1] as Int }
                    "commit" -> (results.removeFirstOrNull() ?: true).also { written ->
                        attempts++
                        committedOn = Thread.currentThread()
                        memory.putAll(staged)
                        if (written) disk.putAll(memory)
                    }
                    "apply" -> Unit
                    else -> error(method)
                }
            }
        }
    }

    private inline fun <reified T> fake(crossinline call: (Any, String, Array<out Any?>) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { self, method, args ->
            call(self, method.name, args.orEmpty())
        } as T
}
