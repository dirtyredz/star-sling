package com.dirtyredz.starsling.session

import com.dirtyredz.starsling.players.profiles.*
import android.app.Application
import androidx.compose.runtime.*
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.accounts.ConsentSettings
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.players.pictures.*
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

    internal fun progressChanged(upload: Boolean = false) {
        games.forEach { it.reloadProgress() }
        if (upload && games.any { it.phone }) refresh()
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
    /** Replaced together with [databaseScope]. */
    internal var storage by mutableStateOf(BoardStorage(app, state.files))
        private set
    private fun transport(database: BoardScope) = WorkerTransport(BuildConfig.SCORE_BASE) { database.canRequest }
    private var http = transport(databaseScope)
    val joined get() = state.active != null
    val scoreHistory get() = state.scoreHistory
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

    private var confirmedRows: Map<String, Standing>? = null
    private lateinit var scores: ScoreRepository
    private lateinit var choices: PictureRepository

    internal val picturedPlayers get() = choices.players

    private val writes = Mutex()
    internal var loaded by mutableStateOf(false)
        private set

    suspend fun load() = writes.withLock {
        if (!loaded) openDatabase()
    }

    private suspend fun openDatabase() {
        loaded = false
        choices = PictureRepository(storage.pictures) { pictures = it }
        val server = if (joined) WorkerScores(http, requireNotNull(device.token)) else null
        val origin = databaseScope
        val progress = if (joined) FamilyProgress(storage.levels, storage.inventory,
            { origin.canSaveTo(databaseScope) && games.any { it.phone } },
            { progressChanged() }, ProgressApi(http, requireNotNull(device.token))::put) else null
        scores = ScoreRepository(storage.scores, server, storage.names, choices, { next ->
            names = next
            games.mapNotNull { it.player?.key }.filterNot(next::visible).forEach(::discarded)
        }, onDiscard = {
            storage.discardProgress(it)
            discarded(it)
        }, onRoster = { roster = it }, onStandings = { list ->
            confirmedRows = list.associateBy { it.player.key }
        }, progress = progress) { rows = it }
        remembered = withContext(Dispatchers.IO) { storage.scores.remembered() }
        choices.load()
        scores.load()
        loaded = true
        status = if (joined) Sharing.Cached else Sharing.Local
    }

    suspend fun choose(origin: BoardScope, name: PlayerName, picture: PlayerPicture) = withContext(NonCancellable) {
        writes.withLock {
            if (!origin.canSaveTo(databaseScope) || !names.visible(name.key)) return@withLock false
            val previous = pictures[name.key] ?: PlayerPicture.fallback(name)
            if (!scores.choosePicture(name, picture) {
                storage.inventory.pictureSaved(name, previous, picture)
            }) return@withLock false
            progressChanged()
            true
        }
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
                storage.close()
                previous.retireFor(next, phoneSettings) { it.delete(app) }
            }
            checkedCode = null
            invitation = null
            confirmedRows = null
            roster = emptyList()
            rows = emptyList()
            pictures = emptyMap()
            remembered = emptyList()
            names = NameState()
            state = next
            databaseScope = BoardScope(next.online)
            storage = BoardStorage(app, next.files)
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
                    confirmedRows = null
                    status = try {
                        scores.refresh(member.accepted) { board.verify() }
                    } catch (_: DeviceRevoked) {
                        withContext(Dispatchers.IO) { board.verify() }
                        Sharing.Rejected
                    }
                    if (member.accepted) confirmedRows?.let { openRequestedReviews(it) }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: DeviceRevoked) {
                    lostAccess()
                } catch (_: UnknownToken) {
                    lostAccess()
                } catch (_: Exception) {
                    status = Sharing.Cached
                }
                if (state.membership.accepted && games.any { it.reviewRequested && it.screen == Screen.Boards }) {
                    message = "Couldn’t refresh Family scores. Connect and try again."
                }
            } while (again && joined)
        }
    }

    private suspend fun openRequestedReviews(confirmed: Map<String, Standing>) {
        if (games.none { it.phone && it.reviewRequested }) return
        val origin = databaseScope
        val players = withContext(Dispatchers.IO) { DeviceImport(app, state).read() }
        if (!origin.canSaveTo(databaseScope)) return
        val review = DeviceReview(origin, state, players, confirmed.filterKeys(names::onBoard), names)
        games.filter { it.phone && it.reviewRequested }.forEach { it.showReview(review) }
    }

    internal fun requestReview(game: GameViewModel) {
        if (!game.phone || !joined || busy || !state.membership.accepted) return
        game.reviewRequested = true
        message = "Refreshing Family scores…"
        refresh()
    }

    internal fun bring(game: GameViewModel, review: DeviceReview, selections: Map<String, ImportChoice>) =
        action(reload = true) {
            val origin = review.origin
            if (!game.phone || game.review !== review || !origin.canSaveTo(databaseScope) ||
                !state.membership.accepted || state.age != review.state.age) return@action
            val batch = review.resolve(selections)
            if (batch.any { !it.ready && it.skip == null }) return@action
            val current = confirmedRows
            val targets = batch.filter { it.ready }
            if (targets.any { row ->
                    val target = requireNotNull(row.destination)
                    !eligible(target) || current == null || current[target.key]?.player?.display != row.match?.player?.display
                }) {
                game.reviewRequested = true
                message = "Family players changed. Refreshing the review…"
                return@action
            }
            val imports = DeviceImport(app, state)
            for (row in targets) {
                val source = row.source
                val target = requireNotNull(row.destination)
                if (!origin.canSaveTo(databaseScope)) return@action
                val best = source.best
                if (best != null) {
                    record(origin, target, best.score, requireNotNull(best.durationMs), best.startLevel, false)
                } else if (row.match == null) {
                    check(state.canAddPlayer)
                    try {
                        withContext(Dispatchers.IO) { api().addPlayer(target) }
                    } catch (failure: ScoreRejected) {
                        if (!failure.terminal) throw failure
                        if (failure.status == 410) scores.discard(target.key)
                        message = "${source.name.display} stays on this phone. Review device players again."
                        continue
                    }
                }
                if (target.key !in pictures && source.picture != null) choose(origin, target, source.picture)
                storage.levels.record(target, source.level)
                storage.inventory.merge(target, source.gear.owned, source.gear.takeIf { source.mapped?.key != target.key })
                imports.remember(source, target)
            }
            progressChanged()
            game.dismissReview(clearMessage = false)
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

    fun verifyUpgrade(game: GameViewModel) = action(reload = true) {
        check(state.online && state.provisional)
        val member = withContext(Dispatchers.IO) { api().current() }
        if (member.board == 0L) {
            transition(state.verified(member), Screen.Boards)
            game.reviewRequested = game.phone
        } else lostAccess()
    }

    fun checkCode(code: String, game: GameViewModel) = action(reload = true) {
        check(state.online && state.membership.board == null)
        val existing = withContext(Dispatchers.IO) {
            val current = installation.registered(http::register) { api().current() }
            if (current.board == null) api().checkCode(code)
            current
        }
        if (existing.board != null) {
            transition(state.verified(existing), Screen.Scores)
            game.reviewRequested = game.phone
        } else checkedCode = code
    }

    fun cancelCode() { checkedCode = null }

    fun enter(game: GameViewModel) = action(reload = true) {
        check(state.online && state.membership.board == null)
        val code = requireNotNull(checkedCode)
        checkedCode = null
        val member = withContext(Dispatchers.IO) { api().enter(code) }
        transition(state.verified(member), Screen.Scores)
        game.reviewRequested = game.phone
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

    fun addPlayer(origin: BoardScope, name: PlayerName, result: (AddPlayerOutcome) -> Unit) = action(reload = true) {
        if (!origin.canSaveTo(databaseScope) || !state.canAddPlayer) return@action
        if (!name.allowedOn(1L, existing = false)) {
            result(AddPlayerOutcome.NameNotAllowed)
            return@action
        }
        try {
            val board = api()
            withContext(Dispatchers.IO) { board.addPlayer(name) }
            result(AddPlayerOutcome.Saved)
        } catch (error: ScoreRejected) {
            result(AddPlayerOutcome.rejected(error.status))
        } catch (error: java.io.IOException) {
            if (error is DeviceRevoked || error is UnknownToken) throw error
            result(AddPlayerOutcome.Offline)
        }
    }

    fun remove(player: PlayerName) = action {
        check(joined && state.membership.accepted && names.onBoard(player.key))
        withContext(Dispatchers.IO) { api().remove(player) }
        scores.discard(player.key)
        message = "Name removed"
    }
}
