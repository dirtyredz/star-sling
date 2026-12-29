package com.dirtyredz.starsling.session

import com.dirtyredz.starsling.players.profiles.*
import androidx.compose.runtime.*
import com.dirtyredz.starsling.gameplay.game.RunEngine
import com.dirtyredz.starsling.gameplay.game.Difficulty
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.store.*

/** Selection is per window. Personal progress is shared by local ID across phone windows. */
internal class PlayerSession(private val app: StarSlingApplication) {
    private val board get() = app.board
    val saves get() = app.accounts.saves
    private val collection get() = board.storage.inventory
    private val levels get() = board.storage.levels
    private var localInventory by mutableStateOf(Inventory())

    private var opened by mutableIntStateOf(1)

    fun reload() {
        if (personalId != null) return
        localInventory = player?.let { collection[it] } ?: Inventory()
        opened = player?.let { levels.highestStart(it, 0) } ?: 1
    }

    var player by mutableStateOf<PlayerName?>(null)
        private set
    var personalId by mutableStateOf<String?>(null)
        private set
    val personal get() = personalId?.let { id -> saves?.players?.find { it.localId == id } }
    val inventory get() = personal?.data?.gear ?: player?.let { localInventory.withPicture(picture(it)) } ?: localInventory
    val best get() = if (personalId != null) personal?.data?.best ?: 0
        else board.names.present(board.rows).find { it.player.key == player?.key }?.score ?: 0
    val highestStart get() = if (personalId != null) personal?.data?.level ?: 1
        else maxOf(opened, Difficulty.highestStart(best))

    fun chosenKey(name: PlayerName) = personalId ?: board.state.preferenceSuffix + "/" + name.key

    fun select(name: PlayerName?) {
        personalId = null
        player = name
        reload()
    }

    fun selectPersonal(id: String): Boolean {
        if (board.joined || board.busy) return false
        val selected = saves?.players?.find { it.localId == id } ?: return false
        personalId = id
        player = requireNotNull(PlayerName.parse(selected.data.label))
        return true
    }

    fun deviceProgress(): Progress? {
        val name = player ?: return null
        if (personalId != null || board.joined || !board.canPlay(name)) return null
        val portrait = picture(name)
        val items = collection[name].withPicture(portrait)
        return Progress(name.display, portrait, best, highestStart, items.owned,
            items.background.id, items.launcher.id, items.balloons.id)
    }

    fun canPlay(name: PlayerName) = if (personalId == null) board.canPlay(name)
        else personal != null && !board.joined && !board.busy

    fun picture(name: PlayerName) = personal?.takeIf { name === player }?.data?.portrait
        ?: board.pictures[name.key] ?: PlayerPicture.fallback(name)

    fun equip(name: PlayerName, item: Item) {
        val id = personalId
        if (id == null) {
            val unlock = item.id !in collection[name].owned
            collection.use(name, item)
            board.progressChanged(unlock)
        } else requireNotNull(saves).edit(id) { it.equip(item) }
    }

    fun start(name: PlayerName, level: Int): RunEngine {
        val id = personalId
        if (id != null) {
            val account = requireNotNull(saves)
            return RunEngine(level) { account.reached(id, it) }
        }
        localInventory = collection[name]
        val progress = levels
        val origin = board.databaseScope
        return RunEngine(level) {
            if (origin.canSaveTo(board.databaseScope) && board.names.visible(name.key) && progress.record(name, it)) {
                board.progressChanged(true)
            }
        }
    }
}
