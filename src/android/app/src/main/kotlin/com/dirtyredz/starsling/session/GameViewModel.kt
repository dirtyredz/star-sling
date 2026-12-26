package com.dirtyredz.starsling.session

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dirtyredz.starsling.game.*
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.scores.*
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.play.Scene
import com.dirtyredz.starsling.settings.BackgroundSetting
import com.dirtyredz.starsling.settings.SettingsRoute
import kotlinx.coroutines.*

enum class Screen { Names, Levels, Playing, Results, Scores, Saving, Loading, Error }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ScoreStore(application)
    private val backgrounds = BackgroundSetting(application)
    internal var background by mutableStateOf(Scene.SunsetClouds)
        private set
    private val levels = ReachedLevels(application)
    private var pictures by mutableStateOf(emptyMap<String, PlayerPicture>())
    private val pictureRepository = PictureRepository(PictureStore(store)) { pictures = it }
    private val repository = ScoreRepository(store,
        if (BuildConfig.SCORE_BASE.isBlank()) null else DeviceScores(WorkerScores(BuildConfig.SCORE_BASE), DeviceToken(application)),
        pictureRepository
    ) { scores = it }
    var sharing by mutableStateOf(if (repository.connected) Sharing.Cached else Sharing.Local)
        private set
    private var refreshAgain = false
    var screen by mutableStateOf(Screen.Loading)
        private set
    var scores by mutableStateOf(emptyList<Best>())
        private set
    var player by mutableStateOf<PlayerName?>(null)
        private set
    var run = RunEngine()
        private set
    var settings by mutableStateOf(SettingsRoute.Closed)
    var paused by mutableStateOf(false)
    var improved = false
        private set
    private var remembered = emptyList<PlayerName>()
    val recentPlayers get() = (scores.filter { it.recent }.map { it.player } + remembered)
        .distinctBy { it.key }.take(3)
    val best get() = scores.find { it.player.key == player?.key }?.score ?: 0
    val highestStart get() = player?.let { levels.highestStart(it, best) } ?: 1

    init { load() }

    private fun load() = viewModelScope.launch {
        screen = Screen.Loading
        try {
            remembered = withContext(Dispatchers.IO) { store.remembered() }
            pictureRepository.load()
            repository.load()
            screen = Screen.Names
            refresh()
        } catch (_: Exception) {
            screen = Screen.Error
        }
    }

    fun picture(name: PlayerName) = pictures[name.key] ?: PlayerPicture.fallback(name)

    private var retryPicture: (() -> Unit)? = null

    fun choosePicture(name: PlayerName, picture: PlayerPicture, playNow: Boolean) {
        screen = Screen.Saving
        viewModelScope.launch {
            try {
                pictureRepository.choose(name, picture)
                if (playNow) start(name) else switchPlayer()
                refresh()
            } catch (_: Exception) {
                retryPicture = { choosePicture(name, picture, playNow) }
                screen = Screen.Error
            }
        }
    }

    fun start(name: PlayerName) {
        player = name
        background = backgrounds[name]
        if (highestStart > 1) screen = Screen.Levels else play(1)
    }

    internal fun chooseBackground(scene: Scene) {
        backgrounds[requireNotNull(player)] = scene
        background = scene
    }

    fun play(level: Int) {
        val name = requireNotNull(player)
        run = RunEngine(level) { levels.record(name, it) }
        paused = settings.covered
        screen = Screen.Playing
    }

    fun finish() {
        val name = requireNotNull(player)
        val score = run.score
        improved = score > best
        screen = Screen.Saving
        viewModelScope.launch {
            try {
                repository.record(name, score, run.durationMs, run.startLevel)
                screen = Screen.Results
                refresh()
            } catch (_: Exception) {
                screen = Screen.Error
            }
        }
    }

    fun retryStorage() {
        retryPicture?.let { retryPicture = null; it(); return }
        if (player == null) load() else finish()
    }

    fun switchPlayer() {
        player = null
        background = Scene.SunsetClouds
        screen = Screen.Names
    }

    fun leaderboard() {
        screen = Screen.Scores
        refresh()
    }

    fun refresh() {
        if (!repository.connected || screen == Screen.Loading || screen == Screen.Error) return
        if (sharing == Sharing.Refreshing) {
            refreshAgain = true
            return
        }
        sharing = Sharing.Refreshing
        viewModelScope.launch {
            do {
                refreshAgain = false
                val status = repository.refresh()
                if (!refreshAgain) sharing = status
            } while (refreshAgain)
        }
    }

    fun back() {
        when (screen) {
            Screen.Playing -> paused = !paused
            Screen.Scores -> screen = if (player == null) Screen.Names else Screen.Results
            Screen.Levels, Screen.Results -> switchPlayer()
            else -> Unit
        }
    }
}
