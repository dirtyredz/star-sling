package com.dirtyredz.starsling.play

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.dirtyredz.starsling.R

internal interface MusicPlayer {
    fun load(ready: (Int) -> Unit)
    fun loop(sample: Int): Int
    fun pause(stream: Int)
    fun resume(stream: Int)
    fun stop(stream: Int)
    fun release()
}

internal class MusicPool(private val context: Context) : MusicPlayer {
    private lateinit var pool: SoundPool

    override fun load(ready: (Int) -> Unit) {
        pool = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        ).build()
        pool.setOnLoadCompleteListener { _, sample, status ->
            if (status == 0) ready(sample)
        }
        pool.load(context, R.raw.music, 1)
    }

    override fun loop(sample: Int) = pool.play(sample, 1f, 1f, 1, -1, 1f)
    override fun pause(stream: Int) = pool.pause(stream)
    override fun resume(stream: Int) = pool.resume(stream)
    override fun stop(stream: Int) = pool.stop(stream)
    override fun release() = pool.release()
}

internal class GameMusic(private val player: MusicPlayer) {
    private var sample = 0
    private var stream = 0
    private var playing = false
    private var released = false
    private var resumed = false
    private var paused = true

    fun load() {
        player.load {
            if (!released) {
                sample = it
                reconcile()
            }
        }
    }

    fun setForeground(value: Boolean) {
        resumed = value
        reconcile()
    }

    fun setPausedByPlayer(value: Boolean) {
        paused = value
        reconcile()
    }

    private fun reconcile() {
        if (released) return
        val wanted = resumed && !paused
        if (wanted == playing) return
        when {
            !wanted -> player.pause(stream)
            stream != 0 -> player.resume(stream)
            sample != 0 -> {
                stream = player.loop(sample)
                sample = 0
            }
        }
        playing = wanted && stream != 0
    }

    fun release() {
        if (released) return
        released = true
        if (stream != 0) player.stop(stream)
        player.release()
    }
}
