package com.dirtyredz.starsling.session

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dirtyredz.starsling.game.*
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.scores.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen { Names, Playing, Results, Scores, Saving, Loading, Error }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ScoreStore(application.filesDir)
    var screen by mutableStateOf(Screen.Loading)
        private set
    var scores by mutableStateOf(emptyList<Best>())
        private set
    var player by mutableStateOf<PlayerName?>(null)
        private set
    var run = RunEngine()
        private set
    var paused by mutableStateOf(false)
        private set
    var improved = false
        private set
    val best get() = scores.find { it.player.key == player?.key }?.score ?: 0

    init { load() }

    private fun load() = viewModelScope.launch {
        screen = Screen.Loading
        try {
            scores = withContext(Dispatchers.IO) { store.read() }
            screen = Screen.Names
        } catch (_: Exception) {
            screen = Screen.Error
        }
    }

    fun start(name: PlayerName) {
        player = name
        run = RunEngine()
        paused = false
        screen = Screen.Playing
    }

    fun finish() {
        val name = requireNotNull(player)
        val updated = scores.record(name, run.score)
        improved = run.score > best
        screen = Screen.Saving
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { store.save(updated) }
                scores = updated
                screen = Screen.Results
            } catch (_: Exception) {
                screen = Screen.Error
            }
        }
    }

    fun retryStorage() {
        if (player == null) load() else finish()
    }

    fun switchPlayer() {
        player = null
        screen = Screen.Names
    }

    fun leaderboard() { screen = Screen.Scores }

    fun back() {
        when (screen) {
            Screen.Playing -> paused = !paused
            Screen.Scores -> screen = if (player == null) Screen.Names else Screen.Results
            Screen.Results -> switchPlayer()
            else -> Unit
        }
    }
}
