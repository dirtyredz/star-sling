package com.dirtyredz.starsling.play

import org.junit.Assert.assertEquals
import org.junit.Test

class GameMusicTest {
    private class Player : MusicPlayer {
        val calls = mutableListOf<String>()
        lateinit var loaded: (Int) -> Unit
        var streamId = 17
        override fun load(ready: (Int) -> Unit) { loaded = ready }
        override fun loop(sample: Int): Int {
            calls.add("loop $sample")
            return streamId
        }
        override fun pause(stream: Int) { calls.add("pause $stream") }
        override fun resume(stream: Int) { calls.add("resume $stream") }
        override fun stop(stream: Int) { calls.add("stop $stream") }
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
        player.loaded(3)
        music.setForeground(true)
        music.setPausedByPlayer(false)
        expect("loop 3")
        music.release()
        music.setForeground(false)
        music.release()
        expect("loop 3", "stop 17", "release")
    }

    @Test fun earlyLoadAndOverlappingPausesInBothOrders() {
        player.loaded(3)
        expect()
        music.setForeground(true)
        music.setPausedByPlayer(true)
        music.setForeground(false)
        music.setForeground(true)
        expect("loop 3", "pause 17")
        music.setPausedByPlayer(false)
        music.setForeground(false)
        music.setPausedByPlayer(true)
        music.setPausedByPlayer(false)
        expect("loop 3", "pause 17", "resume 17", "pause 17")
        music.setForeground(true)
        expect("loop 3", "pause 17", "resume 17", "pause 17", "resume 17")
    }

    @Test fun pauseWhileLoadingDefersStart() {
        music.setForeground(true)
        music.setPausedByPlayer(true)
        player.loaded(3)
        expect()
        music.setPausedByPlayer(false)
        expect("loop 3")
    }

    @Test fun disposedRunIgnoresLateLoad() {
        music.setForeground(true)
        music.release()
        player.loaded(3)
        expect("release")
    }

    @Test fun failedStartStaysSilent() {
        player.streamId = 0
        music.setForeground(true)
        player.loaded(3)
        music.setForeground(false)
        music.setForeground(true)
        music.release()
        expect("loop 3", "release")
    }
}
