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
    private val accounts = (application as StarSlingApplication).accounts
    internal val saves get() = accounts.saves
    internal var personalId by mutableStateOf<String?>(null)
        private set
    internal val personal get() = personalId?.let { id -> saves?.players?.find { it.localId == id } }
    internal val inventory get() = personal?.data?.gear ?: localInventory
    private var localInventory by mutableStateOf(Inventory())
        private set
    private val levels get() = ReachedLevels(getApplication<Application>(), board.state.preferenceSuffix)
    val board = (application as StarSlingApplication).board
    private val chosenLevels = (application as StarSlingApplication).chosenLevels
    private fun chosenKey(name: PlayerName) = personalId ?: board.state.preferenceSuffix + "/" + name.key
    private lateinit var runScope: BoardScope

    internal fun reset(destination: Screen) {
        retryPicture = null
        switchPlayer()
        screen = destination
        previous = Screen.Names
    }

    internal fun discarded(key: String) {
        retryPicture = null
        if (personalId == null && player?.key == key) {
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

    val best get() = personal?.data?.best ?: scores.find { it.player.key == player?.key }?.score ?: 0
    val highestStart get() = personal?.data?.level ?: player?.let { levels.highestStart(it, best) } ?: 1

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

    internal fun refreshPlayers() {
        val controller = accounts.controller ?: return
        if (controller.settings.permission == com.dirtyredz.starsling.accounts.Permission.On) {
            viewModelScope.launch { controller.refresh() }
        }
    }

    internal fun deviceProgress(): Progress? {
        val name = player ?: return null
        if (personalId != null || board.joined || screen != Screen.Hub || !board.canPlay(name)) return null
        val items = collection[name]
        return Progress(name.display, picture(name), best, highestStart, items.owned,
            items.background.id, items.launcher.id, items.balloons.id)
    }

    internal fun selectPersonal(id: String) {
        val selected = saves?.players?.find { it.localId == id } ?: return
        if (board.joined || board.busy) return
        personalId = id
        player = requireNotNull(PlayerName.parse(selected.data.label))
        settings = SettingsRoute.Closed
        screen = Screen.Hub
    }

    internal fun canPlay(name: PlayerName) = if (personalId == null) board.canPlay(name)
        else personal != null && !board.joined && !board.busy

    fun picture(name: PlayerName) = personal?.takeIf { name === player }?.data?.portrait
        ?: board.pictures[name.key] ?: PlayerPicture.fallback(name)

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
        personalId = null
        player = name
        localInventory = collection[name]
        screen = Screen.Hub
    }

    internal fun openStore() {
        if (screen == Screen.Hub && player?.let(::canPlay) == true) screen = Screen.Store
    }

    internal fun equip(item: Item): Boolean {
        val name = player?.takeIf(::canPlay) ?: return false
        if (screen != Screen.Store) return false
        val unlocked = item.id !in inventory.owned
        val id = personalId
        if (id == null) localInventory = collection.use(name, item)
        else saves?.edit(id) { it.equip(item) }
        return unlocked
    }

    /** Hub Play: the picker appears until this player has picked a level. */
    fun begin() {
        val name = player?.takeIf(::canPlay) ?: return
        val level = hubStartLevel(chosenLevels[chosenKey(name)], highestStart)
        if (level == null) screen = Screen.Levels else play(level)
    }

    internal fun changeLevel() {
        if (player?.let(::canPlay) == true) screen = Screen.Levels
    }

    internal fun chooseLevel(level: Int) {
        val name = player?.takeIf(::canPlay) ?: return
        chosenLevels[chosenKey(name)] = level
        play(level)
    }

    fun playAgain() = play(run.startLevel)

    private fun play(level: Int) {
        val name = player?.takeIf(::canPlay) ?: return
        val id = personalId
        runScope = board.databaseScope
        if (id == null) {
            localInventory = collection[name]
            val progress = levels
            run = RunEngine(level) { progress.record(name, it) }
        } else {
            run = RunEngine(level) { saves?.reached(id, it) }
        }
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
        player = null
        personalId = null
        localInventory = Inventory()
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
