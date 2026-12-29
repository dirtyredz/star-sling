package com.dirtyredz.starsling.session

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dirtyredz.starsling.gameplay.game.*
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.scores.*
import com.dirtyredz.starsling.store.*
import com.dirtyredz.starsling.settings.SettingsRoute
import com.dirtyredz.starsling.sharing.BoardScope
import com.dirtyredz.starsling.sharing.DeviceReview
import kotlinx.coroutines.*

enum class Screen { Boards, Names, Hub, Store, Levels, Playing, Results, Scores, Saving, Loading, Error }

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val selection = PlayerSession(application as StarSlingApplication)
    internal val saves get() = selection.saves
    internal val personalId get() = selection.personalId
    internal val personal get() = selection.personal
    internal val inventory get() = selection.inventory
    val board = (application as StarSlingApplication).board
    private val chosenLevels = (application as StarSlingApplication).chosenLevels
    private lateinit var runScope: BoardScope

    internal var review by mutableStateOf<DeviceReview?>(null)
        private set
    internal var reviewRequested = false
    private var afterJoin = false

    internal fun showReview(value: DeviceReview) {
        reviewRequested = false
        if (review == null) afterJoin = screen == Screen.Scores
        if (value.players.isEmpty()) {
            if (!afterJoin) board.message = "No device players to bring."
            return
        }
        if (screen == Screen.Scores) boards()
        if (screen == Screen.Boards) {
            board.message = ""
            review = value
        }
    }

    internal fun dismissReview(clearMessage: Boolean = true) {
        review = null
        if (clearMessage) board.message = ""
        if (afterJoin) screen = Screen.Scores
    }

    internal fun reset(destination: Screen) {
        review = null
        reviewRequested = false
        retryPicture = null
        selection.select(null)
        scoresFrom = Screen.Names
        screen = destination
        previous = Screen.Names
    }

    internal fun discarded(key: String) {
        retryPicture = null
        if (personalId == null && player?.key == key) {
            val stayOnScores = screen == Screen.Scores
            switchPlayer()
            scoresFrom = Screen.Names
            if (stayOnScores) screen = Screen.Scores
        }
    }

    val sharing get() = board.status
    var screen by mutableStateOf(Screen.Loading)
        private set
    val scores get() = board.names.present(board.rows)
    val player get() = selection.player
    var run = RunEngine()
        private set
    var settings by mutableStateOf(SettingsRoute.Closed)
    var paused by mutableStateOf(false)
    var improved = false
        private set
    val recentPlayers get() = board.names.recents(board.rows, board.remembered)
    private val phonePlayers get() = recentPlayers.filter(board::eligible)
    internal val phone get() = playerMenu == Screen.Names
    internal fun reloadProgress() = selection.reload()
    internal fun phoneLaunch() { playerMenu = Screen.Names }
    private var playerMenu = Screen.Hub
    private var scoresFrom = Screen.Names
    internal val scoresPlayer get() = player.takeIf { scoresFrom == Screen.Results }

    internal fun phoneDefault(): PlayerName? = board.phoneSettings.homePlayer(
        board.state, phonePlayers, board.picturedPlayers, scores.map { it.player },
        if (board.joined) emptySet() else board.storage.progressKeys, board::eligible
    )

    internal fun seedPrimary(origin: BoardScope) {
        if (origin.canSaveTo(board.databaseScope) && board.loaded) {
            board.phoneSettings.initialize(board.state.preferenceSuffix, phonePlayers.firstOrNull())
        }
    }

    val best get() = selection.best
    val highestStart get() = selection.highestStart

    init {
        board.attach(this)
        load()
    }

    override fun onCleared() {
        board.detach(this)
        getApplication<StarSlingApplication>().updates.release(this)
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

    internal fun refreshPlayers() {
        val controller = getApplication<StarSlingApplication>().accounts.controller ?: return
        if (controller.settings.permission == com.dirtyredz.starsling.accounts.Permission.On) {
            viewModelScope.launch { controller.refresh() }
        }
    }

    internal fun deviceProgress() = if (screen == playerMenu) selection.deviceProgress() else null

    internal fun selectPersonal(id: String) {
        if (selection.selectPersonal(id)) {
            settings = SettingsRoute.Closed
            screen = playerMenu
        }
    }

    internal fun canPlay(name: PlayerName) = selection.canPlay(name)
    fun picture(name: PlayerName) = selection.picture(name)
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
        selection.select(name)
        screen = playerMenu
    }

    internal fun openStore() {
        if (screen == playerMenu && player?.let(::canPlay) == true) screen = Screen.Store
    }

    internal fun equip(item: Item, onUnlock: () -> Unit) {
        val name = player?.takeIf(::canPlay) ?: return
        val before = inventory
        if (screen != Screen.Store || !before.canUse(item)) return
        if (item is Item.Picture && before.isSelected(item)) return
        val unlocked = item.id !in before.owned
        if (item is Item.Picture && personalId == null) {
            val origin = board.databaseScope
            viewModelScope.launch {
                try {
                    if (!board.choose(origin, name, item.picture)) return@launch
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    return@launch
                }
                if (unlocked) onUnlock()
                refresh()
            }
        } else {
            selection.equip(name, item)
            if (unlocked) onUnlock()
        }
    }

    /** Hub Play: the picker appears until this player has picked a level. */
    fun begin() {
        val name = player?.takeIf(::canPlay) ?: return
        val level = hubStartLevel(chosenLevels[selection.chosenKey(name)], highestStart)
        if (level == null) screen = Screen.Levels else play(level)
    }

    internal fun changeLevel() {
        if (player?.let(::canPlay) == true) screen = Screen.Levels
    }

    internal fun chooseLevel(level: Int) {
        val name = player?.takeIf(::canPlay) ?: return
        chosenLevels[selection.chosenKey(name)] = level
        play(level)
    }

    fun playAgain() = play(run.startLevel)

    private fun play(level: Int) {
        val name = player?.takeIf(::canPlay) ?: return
        runScope = board.databaseScope
        run = selection.start(name, level)
        paused = settings.covered
        screen = Screen.Playing
    }

    fun finish(finished: RunEngine, boardMode: Boolean) {
        val name = player ?: return
        if (finished !== run || !runScope.canSaveTo(board.databaseScope)) return
        val origin = runScope
        val score = finished.score
        improved = score > best
        personalId?.let { id ->
            try {
                requireNotNull(saves).edit(id) { it.copy(best = maxOf(it.best, score)) }
                screen = Screen.Results
            } catch (_: Exception) {
                screen = Screen.Error
            }
            return
        }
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
        selection.select(null)
        screen = Screen.Names
    }

    internal fun returnToPlayer() {
        screen = playerMenu
    }

    fun leaderboard() {
        scoresFrom = screen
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

    internal fun leaveBoards() {
        if (board.busy) return
        reviewRequested = false
        board.clearInvite()
        screen = previous
    }

    fun back() {
        if (board.busy) return
        when (screen) {
            Screen.Playing -> paused = !paused
            Screen.Scores -> screen = scoresFrom
            Screen.Levels, Screen.Store, Screen.Results -> screen = playerMenu
            Screen.Hub -> switchPlayer()
            else -> Unit
        }
    }
}
