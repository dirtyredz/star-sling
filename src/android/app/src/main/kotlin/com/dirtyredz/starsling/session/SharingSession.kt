package com.dirtyredz.starsling.session

import android.app.Application
import androidx.compose.runtime.*
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.accounts.ConsentSettings
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.scores.*
import com.dirtyredz.starsling.sharing.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SharingSession(
    private val app: Application,
    private val scope: CoroutineScope
) {
    private val games = mutableSetOf<GameViewModel>()
    fun attach(game: GameViewModel) { games.add(game) }
    fun detach(game: GameViewModel) {
        games.remove(game)
        if (games.isEmpty()) {
            refreshJob?.cancel()
            clearInvite()
        }
    }

    private fun discarded(key: String) = games.forEach { it.discarded(key) }

    internal val phoneSettings = PhonePlayerSettings(app)
    val configured = BuildConfig.SCORE_BASE.isNotBlank()
    private val device = BoardStore(app)
    internal val installation = InstallationAdapter(device)
    var state by mutableStateOf(device.load(configured))
        private set
    internal val consent = ConsentSettings.open(app, state)
    var databaseScope = BoardScope(state.online)
        private set
    private fun transport(database: BoardScope) = WorkerTransport(BuildConfig.SCORE_BASE) { database.canRequest }
    private var http = transport(databaseScope)
    val joined get() = state.active != null
    fun canPlay(name: PlayerName) = !busy && loaded && eligible(name)
    internal fun eligible(name: PlayerName) = names.visible(name.key) &&
        name.allowedOn(state.active, name.key in names.confirmed, state.pickedNamesOnly)

    var checkedCode by mutableStateOf<String?>(null)
        private set
    val title get() = if (joined) "Family scores" else "Device scores"
    var status by mutableStateOf(Sharing.Local)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
    var invitation by mutableStateOf<Invitation?>(null)
        private set
    var names by mutableStateOf(NameState())
        private set
    private var roster by mutableStateOf(emptyList<PlayerName>())
    val unscored get() = names.unscored(roster, rows)
    var rows by mutableStateOf(emptyList<Best>())
        private set
    var remembered by mutableStateOf(emptyList<PlayerName>())
        private set
    var pictures by mutableStateOf(emptyMap<String, PlayerPicture>())
        private set

    private lateinit var store: ScoreStore
    private lateinit var flags: BoardNames
    private lateinit var scores: ScoreRepository
    private lateinit var choices: PictureRepository

    private val writes = Mutex()
    internal var loaded by mutableStateOf(false)
        private set

    suspend fun load() = writes.withLock {
        if (!loaded) openDatabase()
    }

    private suspend fun openDatabase() {
        loaded = false
        store = ScoreStore(app, state.database)
        flags = BoardNames(store)
        choices = PictureRepository(PictureStore(store)) { pictures = it }
        val server = if (joined) WorkerScores(http, requireNotNull(device.token)) else null
        scores = ScoreRepository(store, server, choices, flags, { next ->
            names = next
            games.mapNotNull { it.player?.key }.filterNot(next::visible).forEach(::discarded)
        }, ::discarded, onRoster = { roster = it }) { rows = it }
        remembered = withContext(Dispatchers.IO) { store.remembered() }
        choices.load()
        scores.load()
        loaded = true
        status = if (joined) Sharing.Cached else Sharing.Local
    }

    suspend fun choose(origin: BoardScope, name: PlayerName, picture: PlayerPicture) = withContext(NonCancellable) {
        writes.withLock { if (origin.canSaveTo(databaseScope) && names.visible(name.key)) choices.choose(name, picture) }
    }

    suspend fun record(origin: BoardScope, name: PlayerName, score: Int, duration: Long, level: Int, boardMode: Boolean) =
        withContext(NonCancellable) {
            writes.withLock {
                if (!origin.canSaveTo(databaseScope) || !names.visible(name.key)) return@withLock
                scores.record(name, score, duration, level)
                if (!boardMode && origin.canSaveTo(databaseScope) && eligible(name) &&
                    rows.any { it.recent && it.player.key == name.key }) {
                    phoneSettings.initialize(state.preferenceSuffix, name)
                }
            }
        }

    private suspend fun transition(next: Installation, destination: Screen = Screen.Names) = writes.withLock {
        databaseScope.close()
        val previous = state
        consent.device(next)
        withContext(NonCancellable) {
            withContext(Dispatchers.IO) {
                device.save(next)
                store.close()
                if (previous.active != null && next.membership.board != previous.active &&
                    previous.database != "scores.db") {
                    check(app.deleteDatabase(previous.database) || !app.getDatabasePath(previous.database).exists())
                    phoneSettings.clear(previous.preferenceSuffix)
                    for (key in listOf("levels", "backgrounds")) {
                        app.getSharedPreferences(key + previous.preferenceSuffix, 0).edit().clear().apply()
                    }
                }
            }
            checkedCode = null
            invitation = null
            roster = emptyList()
            rows = emptyList()
            pictures = emptyMap()
            remembered = emptyList()
            names = NameState()
            state = next
            databaseScope = BoardScope(next.online)
            http = transport(databaseScope)
            games.forEach { it.reset(if (destination == Screen.Boards) destination else Screen.Loading) }
            try {
                openDatabase()
                games.forEach { it.reset(destination) }
            } catch (failure: Exception) {
                games.forEach { it.reset(Screen.Error) }
                throw failure
            }
        }
    }

    private fun api() = BoardApi(http, requireNotNull(device.token), state.active)
    private var refreshJob: Job? = null
    private var again = false

    internal fun refreshAccess() {
        if (joined) return refresh()
        val expected = state.membership.board ?: return
        if (!state.online || state.provisional) return
        action {
            try {
                val member = withContext(Dispatchers.IO) { api().current() }
                if (member.board != expected) lostAccess()
            } catch (_: DeviceRevoked) {
                lostAccess()
            } catch (_: UnknownToken) {
                lostAccess()
            }
        }
    }

    fun refresh() {
        if (!joined || busy || !loaded || games.isEmpty()) return
        if (refreshJob?.isActive == true) {
            again = true
            return
        }
        refreshJob = scope.launch {
            do {
                again = false
                status = Sharing.Refreshing
                try {
                    val board = api()
                    val member = withContext(Dispatchers.IO) { board.verify() }
                    val next = state.verified(member)
                    if (state != next) {
                        withContext(Dispatchers.IO) { device.save(next) }
                        consent.device(next)
                        state = next
                    }
                    status = try {
                        scores.refresh(member.accepted) { board.verify() }
                    } catch (_: DeviceRevoked) {
                        withContext(Dispatchers.IO) { board.verify() }
                        Sharing.Rejected
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: DeviceRevoked) {
                    lostAccess()
                } catch (_: UnknownToken) {
                    lostAccess()
                } catch (_: Exception) {
                    status = Sharing.Cached
                }
            } while (again && joined)
        }
    }

    private suspend fun lostAccess() {
        busy = true
        try {
            transition(state.withoutAccess())
            message = if (state.provisional) "Membership not found. Check again or enter a member’s code."
                else "Board access ended. Ask a grown-up to join again."
        } finally {
            busy = false
        }
    }

    private fun action(reload: Boolean = false, work: suspend () -> Unit) {
        if (!configured || busy || !loaded) return
        busy = true
        message = ""
        scope.launch {
            try {
                refreshJob?.cancelAndJoin()
                if (status == Sharing.Refreshing) status = Sharing.Cached
                work()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if ((joined || state.provisional) && (error is DeviceRevoked || error is UnknownToken)) {
                    lostAccess()
                    return@launch
                }
                message = when (error) {
                    is SharingClosed -> "Board sharing isn’t available yet."
                    is UpdateRequired -> "Update Star Sling to review the latest terms."
                    is ScoreRejected -> when (error.status) {
                        429 -> "Too many tries. Wait a minute and try again."
                        400 -> "Code not valid, already used or expired."
                        else -> "Couldn’t do that. Refresh and try again."
                    }
                    is DeviceRevoked, is UnknownToken -> "Access denied. Ask a grown-up for help."
                    else -> "You’re offline. Connect and try again."
                }
                return@launch
            } finally {
                busy = false
            }
            if (reload) refresh()
        }
    }

    fun setAge(age: DeviceAge) = action {
        check(state.age == null)
        transition(state.copy(age = age), Screen.Boards)
    }

    /** Age corrections go through the grown-ups check. */
    fun clearAge() = action { transition(state.copy(age = null), Screen.Boards) }

    fun toggle() {
        if (!configured || busy || state.age == null) return
        databaseScope.close()
        val previous = http
        scope.launch(Dispatchers.IO) { previous.disconnect() }
        action(reload = true) { transition(state.copy(enabled = !state.enabled), Screen.Boards) }
    }

    fun selectFamily(family: Boolean, destination: Screen) = action(reload = true) {
        check(!family || state.online && !state.provisional && state.membership.board != null)
        transition(state.copy(family = family), destination)
    }

    fun verifyUpgrade() = action(reload = true) {
        check(state.online && state.provisional)
        val member = withContext(Dispatchers.IO) { api().current() }
        if (member.board == 0L) transition(state.verified(member), Screen.Boards)
        else lostAccess()
    }

    fun checkCode(code: String) = action(reload = true) {
        check(state.online && state.membership.board == null)
        val existing = withContext(Dispatchers.IO) {
            val current = installation.registered(http::register) { api().current() }
            if (current.board == null) api().checkCode(code)
            current
        }
        if (existing.board != null) transition(state.verified(existing), Screen.Scores)
        else checkedCode = code
    }

    fun cancelCode() { checkedCode = null }

    fun enter() = action(reload = true) {
        check(state.online && state.membership.board == null)
        val code = requireNotNull(checkedCode)
        checkedCode = null
        val member = withContext(Dispatchers.IO) { api().enter(code) }
        transition(state.verified(member), Screen.Scores)
        message = "You’re in! Pick any family player."
    }

    fun accept() = action(reload = true) {
        check(joined)
        if (state.membership.required != termsVersion) throw UpdateRequired()
        withContext(Dispatchers.IO) { api().accept() }
        val next = state.verified(state.membership.copy(terms = termsVersion))
        withContext(Dispatchers.IO) { device.save(next) }
        consent.device(next)
        state = next
    }

    fun leave() = action {
        check(joined)
        withContext(Dispatchers.IO) { api().leave() }
        transition(state.withoutAccess())
    }

    fun invite() = action {
        check(joined && state.membership.accepted)
        invitation = null
        invitation = withContext(Dispatchers.IO) { api().invite() }
    }

    fun clearInvite() { invitation = null; cancelCode() }

    fun hide(player: PlayerName) = action {
        check(joined && names.visible(player.key))
        withContext(Dispatchers.IO) { flags.hide(player.key) }
        scores.load()
        discarded(player.key)
    }

    fun unhideAll() = action(reload = true) {
        check(joined)
        withContext(Dispatchers.IO) { flags.unhideAll() }
        scores.load()
    }

    fun report(player: PlayerName, reason: Reason) = action {
        check(joined && names.reportable(player.key))
        withContext(Dispatchers.IO) { api().report(player, reason) }
        message = "✓ Report sent"
    }

    fun addPlayer(origin: BoardScope, name: PlayerName, result: (String?) -> Unit) = action(reload = true) {
        if (!origin.canSaveTo(databaseScope) || !state.canAddPlayer) return@action
        if (!name.allowedOn(1L, existing = false)) {
            result("Try another first name or nickname.")
            return@action
        }
        try {
            val board = api()
            withContext(Dispatchers.IO) { board.addPlayer(name) }
            result(null)
        } catch (error: ScoreRejected) {
            result(when (error.status) {
                409 -> "All 32 spots are taken. Play an existing name."
                410 -> "That name was removed. Choose another."
                422 -> "That name isn’t allowed. Try another."
                429 -> "Wait a minute and try again."
                else -> "Couldn’t add this player. Refresh and try again."
            })
        } catch (error: java.io.IOException) {
            if (error is DeviceRevoked || error is UnknownToken) throw error
            result("You’re offline. Connect and try again.")
        }
    }

    fun remove(player: PlayerName) = action {
        check(joined && state.membership.accepted && names.reportable(player.key))
        withContext(Dispatchers.IO) { api().remove(player) }
        scores.discard(player.key)
        message = "Name removed"
    }
}
