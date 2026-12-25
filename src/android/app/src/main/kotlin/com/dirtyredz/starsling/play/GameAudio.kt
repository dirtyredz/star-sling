package com.dirtyredz.starsling.play

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.settings.AudioChoice
import com.dirtyredz.starsling.settings.SoundSetting

private const val voices = 6

class GameAudio(private val context: Context) {
    private val setting = SoundSetting(context, AudioChoice.Sound)
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    private val pool = SoundPool.Builder().setMaxStreams(voices).setAudioAttributes(attributes).build()
    private var pops: PopTrack? = null
    private val sounds = Cue.entries.associateWith { cue ->
        val resource = when (cue) {
            Cue.Launch -> R.raw.launch
            Cue.Pop -> R.raw.pop
            Cue.Miss -> R.raw.miss
            Cue.LevelClear -> R.raw.level_clear
            Cue.NewBest -> R.raw.new_best
        }
        pool.load(context, resource, 1)
    }
    // Every id is kept until stop(), so nothing still sounding is forgotten.
    private val streams = mutableListOf<Int>()
    var resumed = false

    internal fun warmPops() {
        if (setting.enabled) pops = PopTrack(context, attributes)
    }

    internal fun stopPops() {
        pops?.close()
        pops = null
    }

    fun play(cue: Cue, rate: Float = 1f, frame: Long = 0L) {
        val trigger = System.nanoTime()
        if (!resumed || !setting.enabled) return
        if (cue == Cue.Pop && pops?.submit(rate, frame, trigger) == true) return
        val priority = if (cue == Cue.LevelClear || cue == Cue.NewBest) 2 else 1
        val call = System.nanoTime()
        val stream = pool.play(sounds.getValue(cue), 1f, 1f, priority, 0, rate)
        val returned = System.nanoTime()
        if (cue == Cue.Pop) {
            Log.i(timingTag, "path=SoundPool frame=$frame trigger=$trigger pitch=$rate " +
                "play=$call return=$returned stream=$stream ts=na")
        }
        if (stream != 0) streams.add(stream)
    }

    fun stop() {
        streams.forEach(pool::stop)
        streams.clear()
    }

    fun release() {
        stopPops()
        pool.release()
    }
}

/** One sound player for the app, silent while it is in the background. */
@Composable
fun rememberGameAudio(screen: Screen, improved: Boolean, paused: Boolean): GameAudio {
    val context = LocalContext.current.applicationContext
    val audio = remember(context) { GameAudio(context) }
    DisposableEffect(audio) { onDispose { audio.release() } }
    LifecycleResumeEffect(audio) {
        audio.resumed = true
        onPauseOrDispose {
            audio.resumed = false
            audio.stop()
        }
    }
    if (screen == Screen.Playing && !paused) {
        LifecycleResumeEffect(audio) {
            audio.warmPops()
            onPauseOrDispose { audio.stopPops() }
        }
    }
    BackgroundMusic(screen == Screen.Playing, paused)
    var shown by remember { mutableStateOf(screen) }
    LaunchedEffect(screen) {
        if (screen != shown) {
            if (silences(shown, screen)) audio.stop()
            screenCue(shown, screen, improved)?.let { audio.play(it) }
            shown = screen
        }
    }
    return audio
}
