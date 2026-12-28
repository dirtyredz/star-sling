package com.dirtyredz.starsling.gameplay.play.audio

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
        setMusicEnabled(true)
    }

    private fun expect(vararg calls: String) = assertEquals(calls.toList(), player.calls)

    @Test fun savedOffStaysSilentUntilEnabledAndRepeatedOnKeepsOneLoop() {
        music.setMusicEnabled(false)
        music.setForeground(true)
        player.loaded()
        expect()
        music.setMusicEnabled(true)
        music.setMusicEnabled(true)
        expect("start")
        music.setMusicEnabled(false)
        music.setMusicEnabled(true)
        expect("start", "pause", "resume")
    }

    @Test fun lateLoadStartsOnceAndDepartureStopsTheStream() {
        music.setForeground(true)
        expect()
        player.loaded()
        music.setForeground(true)
        music.setMusicEnabled(true)
        expect("start")
        music.release()
        music.setForeground(false)
        music.release()
        expect("start", "stop", "release")
    }

    @Test fun musicSwitchAndBackgroundInBothOrders() {
        player.loaded()
        expect()
        music.setForeground(true)
        music.setMusicEnabled(false)
        music.setForeground(false)
        music.setForeground(true)
        expect("start", "pause")
        music.setMusicEnabled(true)
        music.setForeground(false)
        music.setMusicEnabled(false)
        music.setMusicEnabled(true)
        expect("start", "pause", "resume", "pause")
        music.setForeground(true)
        expect("start", "pause", "resume", "pause", "resume")
    }

    @Test fun musicOffWhileLoadingDefersStart() {
        music.setForeground(true)
        music.setMusicEnabled(false)
        player.loaded()
        expect()
        music.setMusicEnabled(true)
        expect("start")
    }

    @Test fun disposedAppIgnoresLateLoad() {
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
