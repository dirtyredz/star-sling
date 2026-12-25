package com.dirtyredz.starsling.play

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.settings.AudioChoice
import com.dirtyredz.starsling.settings.SoundSetting

private const val voices = 6

class GameAudio(context: Context) {
    private val setting = SoundSetting(context, AudioChoice.Sound)
    private val pool = SoundPool.Builder().setMaxStreams(voices).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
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

    fun play(cue: Cue, rate: Float = 1f) {
        if (!resumed || !setting.enabled) return
        // Jingles outrank pops when every voice is busy.
        val priority = if (cue == Cue.LevelClear || cue == Cue.NewBest) 2 else 1
        val stream = pool.play(sounds.getValue(cue), 1f, 1f, priority, 0, rate)
        if (stream != 0) streams.add(stream)
    }

    fun stop() {
        streams.forEach(pool::stop)
        streams.clear()
    }

    fun release() = pool.release()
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
    if (screen == Screen.Playing && remember(context) { SoundSetting(context, AudioChoice.Music).enabled }) {
        val music = remember(context) { GameMusic(MusicPool(context)) }
        DisposableEffect(music) {
            music.load()
            onDispose { music.release() }
        }
        LifecycleResumeEffect(music) {
            music.setForeground(true)
            onPauseOrDispose { music.setForeground(false) }
        }
        SideEffect { music.setPausedByPlayer(paused) }
    }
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
