package com.dirtyredz.starsling.gameplay.play.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.settings.AudioChoice
import com.dirtyredz.starsling.settings.observeAudioChoice

/** The one music loop. */
internal interface MusicPlayer {
    fun load(ready: () -> Unit)
    fun start(): Boolean
    fun pause()
    fun resume()
    fun stop()
    fun release()
}

internal class MusicPool(private val context: Context) : MusicPlayer {
    private lateinit var pool: SoundPool
    private var sample = 0
    private var stream = 0

    override fun load(ready: () -> Unit) {
        pool = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        ).build()
        pool.setOnLoadCompleteListener { _, loaded, status ->
            if (status == 0) {
                sample = loaded
                ready()
            }
        }
        pool.load(context, R.raw.music, 1)
    }

    override fun start(): Boolean {
        stream = pool.play(sample, 1f, 1f, 1, -1, 1f)
        return stream != 0
    }

    override fun pause() = pool.pause(stream)
    override fun resume() = pool.resume(stream)
    override fun stop() = pool.stop(stream)
    override fun release() = pool.release()
}

internal class GameMusic(private val player: MusicPlayer) {
    private var ready = false
    private var started = false
    private var playing = false
    private var released = false
    private var resumed = false
    private var enabled = false

    fun load() {
        player.load {
            if (!released) {
                ready = true
                reconcile()
            }
        }
    }

    fun setForeground(value: Boolean) {
        resumed = value
        reconcile()
    }

    fun setMusicEnabled(value: Boolean) {
        enabled = value
        reconcile()
    }

    private fun reconcile() {
        if (released) return
        val wanted = resumed && enabled
        if (wanted == playing) return
        when {
            !wanted -> player.pause()
            started -> player.resume()
            ready -> {
                started = player.start()
                ready = false
            }
        }
        playing = wanted && started
    }

    fun release() {
        if (released) return
        released = true
        if (started) player.stop()
        player.release()
    }
}

@Composable
internal fun BackgroundMusic() {
    val context = LocalContext.current.applicationContext
    val music = remember(context) { GameMusic(MusicPool(context)) }
    DisposableEffect(music) {
        val unsubscribe = observeAudioChoice(context, AudioChoice.Music, music::setMusicEnabled)
        music.load()
        onDispose {
            unsubscribe()
            music.release()
        }
    }
    LifecycleResumeEffect(music) {
        music.setForeground(true)
        onPauseOrDispose { music.setForeground(false) }
    }
}
