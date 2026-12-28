package com.dirtyredz.starsling.accounts

import com.dirtyredz.starsling.players.profiles.*
import android.content.Context
import androidx.compose.runtime.*
import com.dirtyredz.gameservices.accounts.*
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import kotlinx.coroutines.*

private fun Profile.savedPlayer(): SavedPlayer {
    check(rules == 1)
    val label = name?.let(PlayerName::parse)?.display ?: "Player"
    return SavedPlayer(id, revision, saved, Progress(label, PlayerPicture.fromId(picture), best,
        maxOf(progress.toInt(), reachedLevel ?: 1), ownedIds.toSet(), background, launcher, balloons))
}

private class SessionPlayers(private val session: AccountSession) : PlayerAccount {
    override val account = session.account
    override suspend fun restore() = session.restore().map { it.savedPlayer() }
    override suspend fun preview(data: Progress, profile: String?): SavedPlayer? {
        val owned = if (profile == null) emptySet() else data.owned
        return session.preview(data.payload(owned), profile).current?.savedPlayer()
    }

    private suspend fun entry(id: String) = session.status().singleOrNull { it.localId == id }
    override suspend fun status(id: String) = entry(id).let { SaveState(it?.pending != null, it?.receipt) }
    override suspend fun discard(id: String) = session.discard(requireNotNull(entry(id)?.pending))
    override suspend fun sync(id: String) = session.sync(requireNotNull(entry(id)?.pending))

    override suspend fun queue(player: PersonalPlayer) {
        if (player.profile == null) {
            session.attach(player.localId, player.data.payload())
        } else {
            val latest = requireNotNull(session.preview(player.data.payload(player.data.owned), player.profile).current)
            if (latest.id != player.profile || latest.rules != 1 || latest.revision != player.revision) {
                throw AccountRejected(409)
            }
            session.save(player.localId, player.data.payload(latest.ownedIds.toSet()), latest)
        }
    }
}

internal class PlayerSaves(context: Context, private val settings: ConsentSettings, levels: MutableMap<String, Int>) {
    private val scope = MainScope()
    private val storage by lazy { openProtectedPlayers(context, levels) }
    private var generation = -1
    private var session by mutableStateOf<PlayerAccount?>(null)
    val active get() = session?.takeIf { generation == settings.generation && settings.permission == Permission.On }
    val players get() = active?.let { storage.players(it.account) }.orEmpty()
    var available by mutableStateOf<List<SavedPlayer>?>(null)
        private set
    val numbers get() = AccountNumbers(available.orEmpty(), players)
    var failed by mutableStateOf(false)
        private set
    private var job: Job? = null
    private val saving = CoalescedJob(scope) { synchronize() }

    lateinit var invalidated: () -> Unit

    suspend fun clear(account: String, profile: String?) {
        job?.cancel()
        storage.clear(account, profile)
    }

    private fun failed(api: PlayerAccount, error: Exception) {
        if (api !== active) return
        if (error is RecoveryRequired || error is AccountRejected && error.status in listOf(401, 403)) invalidated()
        else failed = true
    }

    fun connect(value: AccountSession?, restored: List<Profile>? = null) {
        val previous = active
        if (previous?.account != value?.account || previous == null) {
            job?.cancel()
            available = null
            failed = false
        }
        generation = settings.generation
        session = value?.let(::SessionPlayers)
        if (value != null) refresh(restored)
    }

    fun refresh(restored: List<Profile>? = null) {
        val api = active ?: return
        job?.cancel()
        job = scope.launch {
            try {
                if (restored != null) storage.reconcile(api, restored.map { it.id }.toSet())
                val pending = players.any { it.dirty }
                storage.synchronize(api)
                val rows = if (pending || restored == null) api.restore() else restored.map { it.savedPlayer() }
                if (api !== active) return@launch
                available = rows.sortedBy { it.id }
                val known = players.mapNotNull { it.profile }.toSet()
                storage.restore(api.account, rows.filter { it.id in known })
                failed = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                failed(api, error)
            }
        }
    }

    fun restoreAll() {
        storage.restore(requireNotNull(active).account, requireNotNull(available))
    }

    suspend fun preview(device: Progress, profile: String?) =
        storage.preview(requireNotNull(active), device, profile)

    suspend fun confirm(preview: SavePreview): PersonalPlayer {
        val player = storage.confirm(requireNotNull(active), preview)
        refresh()
        return player
    }

    fun edit(id: String, change: (Progress) -> Progress) {
        storage.edit(id, change)
        saving.request()
    }

    fun reached(id: String, level: Int) {
        storage.reached(id, level)
        saving.request()
    }

    private suspend fun synchronize() {
        val api = active ?: return
        try {
            storage.synchronize(api)
            if (api === active) failed = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            failed(api, error)
        }
    }
}
