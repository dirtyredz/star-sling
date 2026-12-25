package com.dirtyredz.starsling.play

import org.junit.Assert.assertEquals
import org.junit.Test

class GameMusicTest {
    private class Player : MusicPlayer {
        val calls = mutableListOf<String>()
        lateinit var loaded: () -> Unit
        var starts = true
        override fun load(ready: () -> Unit) { loaded = ready }
        override fun start(): Boolean {
            calls.add("start")
            return starts
        }
        override fun pause() { calls.add("pause") }
        override fun resume() { calls.add("resume") }
        override fun stop() { calls.add("stop") }
        override fun release() { calls.add("release") }
    }

    private val player = Player()
    private val music = GameMusic(player).apply {
        load()
        setPausedByPlayer(false)
    }

    private fun expect(vararg calls: String) = assertEquals(calls.toList(), player.calls)

    @Test fun lateLoadStartsOnceAndDepartureStopsTheStream() {
        music.setForeground(true)
        expect()
        player.loaded()
        music.setForeground(true)
        music.setPausedByPlayer(false)
        expect("start")
        music.release()
        music.setForeground(false)
        music.release()
        expect("start", "stop", "release")
    }

    @Test fun earlyLoadAndOverlappingPausesInBothOrders() {
        player.loaded()
        expect()
        music.setForeground(true)
        music.setPausedByPlayer(true)
        music.setForeground(false)
        music.setForeground(true)
        expect("start", "pause")
        music.setPausedByPlayer(false)
        music.setForeground(false)
        music.setPausedByPlayer(true)
        music.setPausedByPlayer(false)
        expect("start", "pause", "resume", "pause")
        music.setForeground(true)
        expect("start", "pause", "resume", "pause", "resume")
    }

    @Test fun pauseWhileLoadingDefersStart() {
        music.setForeground(true)
        music.setPausedByPlayer(true)
        player.loaded()
        expect()
        music.setPausedByPlayer(false)
        expect("start")
    }

    @Test fun disposedRunIgnoresLateLoad() {
        music.setForeground(true)
        music.release()
        player.loaded()
        expect("release")
    }

    @Test fun failedStartStaysSilent() {
        player.starts = false
        music.setForeground(true)
        player.loaded()
        music.setForeground(false)
        music.setForeground(true)
        music.release()
        expect("start", "release")
    }
}
