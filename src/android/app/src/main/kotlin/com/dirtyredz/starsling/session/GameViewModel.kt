package com.dirtyredz.starsling.session

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dirtyredz.starsling.game.*
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.scores.*
import com.dirtyredz.starsling.store.*
import com.dirtyredz.starsling.settings.SettingsRoute
import com.dirtyredz.starsling.sharing.BoardScope
import kotlinx.coroutines.*

enum class Screen { Boards, Names, Hub, Store, Levels, Playing, Results, Scores, Saving, Loading, Error }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val collection get() = PlayerInventory(getApplication<Application>(), board.state.preferenceSuffix)
    internal var inventory by mutableStateOf(Inventory())
        private set
    private val levels get() = ReachedLevels(getApplication<Application>(), board.state.preferenceSuffix)
    val board = (application as StarSlingApplication).board
    private val chosenLevels = (application as StarSlingApplication).chosenLevels
    private fun chosenKey(name: PlayerName) = board.state.preferenceSuffix + "/" + name.key
    private lateinit var runScope: BoardScope

    internal fun reset(destination: Screen) {
        retryPicture = null
        switchPlayer()
        screen = destination
        previous = Screen.Names
    }

    internal fun discarded(key: String) {
        retryPicture = null
        if (player?.key == key) {
            val stayOnScores = screen == Screen.Scores
            switchPlayer()
            if (stayOnScores) screen = Screen.Scores
        }
    }

    val sharing get() = board.status
    var screen by mutableStateOf(Screen.Loading)
        private set
    val scores get() = board.names.present(board.rows)
    var player by mutableStateOf<PlayerName?>(null)
        private set
    var run = RunEngine()
        private set
    var settings by mutableStateOf(SettingsRoute.Closed)
    var paused by mutableStateOf(false)
    var improved = false
        private set
    val recentPlayers get() = board.names.recents(board.rows, board.remembered)
    internal val phonePlayers get() = recentPlayers.filter(board::eligible)

    internal fun seedPrimary(origin: BoardScope) {
        if (origin.canSaveTo(board.databaseScope) && board.loaded) {
            board.phoneSettings.initialize(board.state.preferenceSuffix, phonePlayers.firstOrNull())
        }
    }

    internal fun selectPrimary(origin: BoardScope, name: PlayerName): Boolean {
        if (!origin.canSaveTo(board.databaseScope) || !board.canPlay(name) ||
            phonePlayers.none { it.key == name.key }) return false
        board.phoneSettings.select(board.state.preferenceSuffix, name)
        return true
    }

    val best get() = scores.find { it.player.key == player?.key }?.score ?: 0
    val highestStart get() = player?.let { levels.highestStart(it, best) } ?: 1

    init {
        board.attach(this)
        load()
    }

    override fun onCleared() {
        board.detach(this)
        super.onCleared()
    }

    private fun load() = viewModelScope.launch {
        screen = Screen.Loading
        try {
            board.load()
            screen = Screen.Names
            refresh()
        } catch (_: Exception) {
            screen = Screen.Error
        }
    }

    fun picture(name: PlayerName) = board.pictures[name.key] ?: PlayerPicture.fallback(name)

    private var retryPicture: (() -> Unit)? = null

    fun choosePicture(name: PlayerName, picture: PlayerPicture, playNow: Boolean) {
        if (!board.canPlay(name)) return
        val origin = board.databaseScope
        screen = Screen.Saving
        viewModelScope.launch {
            try {
                board.choose(origin, name, picture)
                if (!origin.canSaveTo(board.databaseScope)) return@launch
                if (playNow && board.canPlay(name)) selectPlayer(name) else switchPlayer()
                refresh()
            } catch (_: Exception) {
                if (!origin.canSaveTo(board.databaseScope)) return@launch
                retryPicture = { if (origin.canSaveTo(board.databaseScope) && board.canPlay(name)) choosePicture(name, picture, playNow) else switchPlayer() }
                screen = Screen.Error
            }
        }
    }

    /** A shared player keeps the picture it already has. */
    fun startPicked(name: PlayerName, picture: PlayerPicture) {
        if (name.key in board.pictures) selectPlayer(name) else choosePicture(name, picture, playNow = true)
    }

    fun selectPlayer(name: PlayerName) {
        if (!board.canPlay(name)) return
        player = name
        inventory = collection[name]
        screen = Screen.Hub
    }

    internal fun openStore() {
        if (screen == Screen.Hub && player?.let(board::canPlay) == true) screen = Screen.Store
    }

    internal fun equip(item: Item): Boolean {
        val name = player?.takeIf(board::canPlay) ?: return false
        if (screen != Screen.Store) return false
        val unlocked = item.id !in inventory.owned
        inventory = collection.use(name, item)
        return unlocked
    }

    /** Hub Play: the picker appears until this player has picked a level. */
    fun begin() {
        val name = player?.takeIf(board::canPlay) ?: return
        inventory = collection[name]
        val chosen = chosenLevels[chosenKey(name)]
        if (chosen == null && highestStart > 1) screen = Screen.Levels else play(chosen ?: 1)
    }

    internal fun changeLevel() {
        val name = player?.takeIf(board::canPlay) ?: return
        inventory = collection[name]
        screen = Screen.Levels
    }

    internal fun chooseLevel(level: Int) {
        val name = player?.takeIf(board::canPlay) ?: return
        chosenLevels[chosenKey(name)] = level
        play(level)
    }

    fun playAgain() = play(run.startLevel)

    private fun play(level: Int) {
        val name = player?.takeIf(board::canPlay) ?: return
        runScope = board.databaseScope
        val progress = levels
        run = RunEngine(level) { progress.record(name, it) }
        paused = settings.covered
        screen = Screen.Playing
    }

    fun finish(finished: RunEngine, boardMode: Boolean) {
        val name = player ?: return
        if (finished !== run || !runScope.canSaveTo(board.databaseScope)) return
        val origin = runScope
        val score = finished.score
        improved = score > best
        screen = Screen.Saving
        viewModelScope.launch {
            try {
                board.record(origin, name, score, finished.durationMs, finished.startLevel, boardMode)
                if (origin.canSaveTo(board.databaseScope) && player == name) screen = Screen.Results
                refresh()
            } catch (_: Exception) {
                if (!origin.canSaveTo(board.databaseScope)) return@launch
                screen = Screen.Error
            }
        }
    }

    fun retryStorage(boardMode: Boolean) {
        retryPicture?.let { retryPicture = null; it(); return }
        if (player == null) load() else finish(run, boardMode)
    }

    fun switchPlayer() {
        player = null
        inventory = Inventory()
        screen = Screen.Names
    }

    fun leaderboard() {
        screen = Screen.Scores
        refresh()
    }

    fun refresh() {
        if (screen != Screen.Loading && screen != Screen.Error) board.refresh()
    }

    private var previous = Screen.Names

    fun boards() {
        settings = SettingsRoute.Closed
        previous = screen
        board.message = ""
        screen = Screen.Boards
    }

    fun back() {
        if (board.busy) return
        when (screen) {
            Screen.Boards -> {
                if (board.checkedCode != null) {
                    board.cancelCode()
                    return
                }
                board.clearInvite()
                screen = previous
            }
            Screen.Playing -> paused = !paused
            Screen.Scores -> screen = if (player == null) Screen.Names else Screen.Results
            Screen.Levels, Screen.Store, Screen.Results -> screen = Screen.Hub
            Screen.Hub -> switchPlayer()
            else -> Unit
        }
    }
}
