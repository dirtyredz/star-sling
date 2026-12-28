package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.store.Inventory
import com.dirtyredz.starsling.store.PlayerInventory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Only final standings supply destinations. Preferences retain any unsent difference. */
class FamilyProgress internal constructor(
    private val levels: ReachedLevels,
    private val inventory: PlayerInventory,
    private val active: () -> Boolean,
    private val changed: () -> Unit,
    private val put: (PlayerName, SharedProgress) -> SharedProgress
) {
    private val starters = Inventory().owned

    private fun merge(player: PlayerName, remote: SharedProgress) {
        levels.record(player, remote.reachedLevel)
        inventory.merge(player, remote.ownedIds)
    }

    internal suspend fun reconcile(rows: List<Standing>, discard: suspend (String) -> Unit): Boolean {
        if (!active() || rows.any { it.progress == null }) return false
        for (row in rows) merge(row.player, requireNotNull(row.progress))
        changed()
        var removed = false
        for (row in rows) {
            if (!active()) break
            val player = row.player
            val remote = requireNotNull(row.progress)
            val level = levels.highestStart(player, 0).coerceAtMost(sharedLevelLimit)
            val owned = inventory[player].owned.intersect(sharedItems) - starters
            if (level <= remote.reachedLevel && remote.ownedIds.containsAll(owned)) continue
            try {
                val reply = withContext(Dispatchers.IO) { put(player, SharedProgress(level, owned)) }
                if (!active()) break
                merge(player, reply)
                changed()
            } catch (error: ScoreRejected) {
                when (error.status) {
                    409 -> continue
                    410 -> if (active()) {
                        discard(player.key)
                        removed = true
                    }
                    404, 405 -> break
                    else -> throw error
                }
            }
        }
        return removed
    }
}
