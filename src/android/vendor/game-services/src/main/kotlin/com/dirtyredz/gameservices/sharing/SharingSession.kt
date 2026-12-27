package com.dirtyredz.gameservices.sharing

import com.dirtyredz.gameservices.players.*
import com.dirtyredz.gameservices.scores.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Use one session per installation on a single dispatcher shared by all game windows. */
class SharingSession private constructor(
    private val device: FamilyStorage,
    private val base: String,
    private val scope: CoroutineScope,
    private var installation: Installation
) {
    companion object {
        suspend fun open(device: FamilyStorage, base: String, scope: CoroutineScope): SharingSession {
            val state = withContext(Dispatchers.IO) { device.load(base.isNotBlank()) }
            return SharingSession(device, base.trimEnd('/'), scope, state).also { it.openDatabase() }
        }
    }

    private var origin = BoardScope(installation.online)
    private fun transport(board: BoardScope) = WorkerTransport(base) { board.canRequest }
    private var http = transport(origin)
    private fun api() = BoardApi(http, requireNotNull(device.token), installation.active)
    private lateinit var data: BoardData
    private lateinit var scores: ScoreRepository
    private lateinit var choices: PictureRepository
    private var names = NameState()
    private var rows = emptyList<Best>()
    private var remembered = emptyList<PlayerName>()
    private var roster = emptyList<PlayerName>()
    private var pictures = emptyMap<String, PlayerPicture>()
    private var invitation: Invitation? = null
    private var checkedCode: String? = null
    private var status = Sharing.Local
    private var busy = false
    private var loaded = false
    private val writes = Mutex()
    private var refreshJob: Job? = null
    private var again = false

    private fun snapshot() = FamilyState(
        installation, origin, busy || !loaded, status,
        invitation, checkedCode != null, names, rows, remembered, roster, pictures
    )
    private val updates = MutableStateFlow(snapshot())
    val state = updates.asStateFlow()
    private fun publish() {
        updates.value = snapshot()
    }

    private suspend fun openDatabase() {
        data = withContext(Dispatchers.IO) { device.open(installation.database) }
        try {
            remembered = withContext(Dispatchers.IO) { data.remembered() }
            choices = PictureRepository(data.pictures) { pictures = it }
            val server = installation.active?.let { WorkerScores(http, requireNotNull(device.token)) }
            scores = ScoreRepository(
                data.scores,
                server,
                choices,
                data.names,
                onNames = { names = it },
                onRoster = { roster = it },
                installation = installation
            ) { rows = it }
            choices.load()
            scores.load()
            loaded = true
            status = if (server == null) Sharing.Local else Sharing.Cached
            publish()
        } catch (failure: Throwable) {
            withContext(NonCancellable + Dispatchers.IO) { data.close() }
            throw failure
        }
    }

    private suspend fun save(next: Installation) {
        withContext(Dispatchers.IO) { device.save(next) }
        installation = next
    }

    private suspend fun transition(next: Installation?) = withContext(NonCancellable) {
        origin.close()
        writes.withLock {
            val previous = installation
            loaded = false
            checkedCode = null
            invitation = null
            roster = emptyList()
            rows = emptyList()
            pictures = emptyMap()
            remembered = emptyList()
            names = NameState()
            publish()
            withContext(Dispatchers.IO) { data.close() }
            if (next != null) {
                save(next)
                if (previous.active != null && next.membership.board != previous.active &&
                    previous.database.startsWith("board-")
                ) {
                    withContext(Dispatchers.IO) {
                        device.deleteFamily(previous.database, previous.preferenceSuffix)
                    }
                }
                origin = BoardScope(next.online)
                http = transport(origin)
                openDatabase()
            }
        }
    }

    private suspend fun commit(from: BoardScope, name: PlayerName, block: suspend () -> Unit) =
        withContext(NonCancellable) {
            writes.withLock {
                if (!from.canSaveTo(origin) || !loaded || !snapshot().allowed(name)) return@withLock false
                block()
                publish()
                true
            }
        }

    suspend fun choose(from: BoardScope, name: PlayerName, picture: PlayerPicture) =
        commit(from, name) { choices.choose(name, picture) }

    suspend fun record(from: BoardScope, name: PlayerName, score: Int, durationMs: Long, startLevel: Int) =
        commit(from, name) { scores.record(name, score, durationMs, startLevel) }

    fun refresh() {
        if (!loaded || busy || installation.active == null) return
        if (refreshJob?.isActive == true) {
            again = true
            return
        }
        refreshJob = scope.launch {
            do {
                again = false
                status = Sharing.Refreshing
                publish()
                try {
                    val board = api()
                    val member = withContext(Dispatchers.IO) { board.verify() }
                    val next = installation.verified(member)
                    if (installation != next) save(next)
                    status = try {
                        scores.refresh(member.accepted) { board.verify() }
                    } catch (_: DeviceRevoked) {
                        withContext(Dispatchers.IO) { board.verify() }
                        Sharing.Rejected
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    if (failure is DeviceRevoked || failure is UnknownToken) {
                        transition(installation.withoutAccess())
                        status = Sharing.Rejected
                    } else {
                        status = Sharing.Cached
                    }
                } finally {
                    publish()
                }
            } while (again && !busy && installation.active != null)
        }
    }

    private suspend fun action(reload: Boolean = false, disconnect: Boolean = false, work: suspend () -> Unit) {
        check(loaded && !busy)
        busy = true
        publish()
        try {
            if (disconnect) {
                origin.close()
                withContext(NonCancellable + Dispatchers.IO) { http.disconnect() }
            }
            withContext(NonCancellable) {
                refreshJob?.cancelAndJoin()
                if (status == Sharing.Refreshing) status = Sharing.Cached
                work()
            }
        } catch (error: IOException) {
            if ((error is DeviceRevoked || error is UnknownToken) &&
                (installation.active != null || installation.provisional) && loaded
            ) {
                transition(installation.withoutAccess())
            }
            throw error
        } finally {
            busy = false
            publish()
        }
        if (reload) refresh()
    }

    suspend fun close() = action(disconnect = true) { transition(null) }

    suspend fun setAge(age: DeviceAge) = action(reload = true) {
        check(installation.age == null)
        transition(installation.copy(age = age))
    }

    suspend fun clearAge() = action(disconnect = true) {
        transition(installation.copy(age = null))
    }

    suspend fun toggle() {
        check(base.isNotBlank() && installation.age != null)
        action(reload = true, disconnect = true) {
            transition(installation.copy(enabled = !installation.enabled))
        }
    }

    suspend fun selectFamily(family: Boolean) = action(reload = true) {
        check(
            !family || (installation.online && !installation.provisional && installation.membership.board != null)
        )
        transition(installation.copy(family = family))
    }

    suspend fun verifyUpgrade() = action(reload = true) {
        check(installation.online && installation.provisional)
        val member = withContext(Dispatchers.IO) { api().current() }
        transition(if (member.board == 0L) installation.verified(member) else installation.withoutAccess())
    }

    private suspend fun prepare(): Membership = withContext(Dispatchers.IO) {
        check(installation.online && installation.membership.board == null)
        val token = device.credential { http.register() }
        try {
            api().current()
        } catch (_: UnknownToken) {
            device.credential(token) { http.register() }
            api().current()
        }
    }

    suspend fun create() = action(reload = true) {
        val current = prepare()
        val member = if (current.board == null) withContext(Dispatchers.IO) { api().create() } else current
        transition(installation.verified(member))
    }

    suspend fun checkCode(code: String) = action(reload = true) {
        checkedCode = null
        val current = prepare()
        if (current.board != null) {
            transition(installation.verified(current))
        } else {
            withContext(Dispatchers.IO) { api().checkCode(code) }
            checkedCode = code
        }
    }

    fun clearInvite() {
        invitation = null
        checkedCode = null
        publish()
    }

    suspend fun enter() = action(reload = true) {
        check(installation.online && installation.membership.board == null)
        val code = requireNotNull(checkedCode)
        checkedCode = null
        val member = withContext(Dispatchers.IO) { api().enter(code) }
        transition(installation.verified(member))
    }

    suspend fun accept() = action(reload = true) {
        check(installation.active != null)
        if (installation.membership.required != termsVersion) throw UpdateRequired()
        withContext(Dispatchers.IO) { api().accept() }
        save(installation.verified(installation.membership.copy(terms = termsVersion)))
    }

    suspend fun leave() = action {
        check(installation.active != null)
        withContext(Dispatchers.IO) { api().leave() }
        transition(installation.withoutAccess())
    }

    suspend fun invite() = action {
        check(installation.active != null && installation.membership.accepted)
        invitation = null
        invitation = withContext(Dispatchers.IO) { api().invite() }
    }

    suspend fun addPlayer(from: BoardScope, name: PlayerName) = action(reload = true) {
        check(from.canSaveTo(origin) && installation.canAddPlayer)
        require(name.validForSetup())
        withContext(Dispatchers.IO) { api().addPlayer(name) }
    }

    suspend fun hide(player: PlayerName) = action {
        check(installation.active != null && names.visible(player.key))
        writes.withLock {
            withContext(Dispatchers.IO) { data.names.hide(player.key) }
            scores.load()
        }
    }

    suspend fun unhideAll() = action(reload = true) {
        check(installation.active != null)
        withContext(Dispatchers.IO) { data.names.unhideAll() }
        scores.load()
    }

    suspend fun report(player: PlayerName, reason: Reason) = action {
        check(snapshot().reportable(player))
        withContext(Dispatchers.IO) { api().report(player, reason) }
    }

    suspend fun remove(player: PlayerName) = action {
        check(installation.membership.accepted && snapshot().reportable(player))
        withContext(Dispatchers.IO) { api().remove(player) }
        writes.withLock { scores.discard(player.key) }
    }
}
