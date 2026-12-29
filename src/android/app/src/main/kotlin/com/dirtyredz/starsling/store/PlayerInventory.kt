package com.dirtyredz.starsling.store

import android.content.SharedPreferences
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PlayerPicture

internal class PlayerInventory(
    private val read: (String) -> String?,
    private val save: (Map<String, String>) -> Unit
) {
    @Synchronized
    operator fun get(player: PlayerName): Inventory {
        val key = player.key
        val scene = read(key)
        val launcher = read("$key.launcher")
        val balloons = read("$key.balloons")
        return Inventory(
            StoreCatalog.backgrounds.find { it.preference == scene } ?: StoreCatalog.sunset,
            StoreCatalog.launchers.find { it.id == launcher } ?: StoreCatalog.sling,
            StoreCatalog.balloons.find { it.id == balloons } ?: StoreCatalog.smiles,
            read("$key.owned")?.split(',')?.toSet().orEmpty()
        )
    }

    @Synchronized
    fun merge(player: PlayerName, ids: Set<String>, seed: Inventory? = null): Inventory {
        val key = player.key
        val before = get(player)
        val changes = mutableMapOf<String, String>()
        if (seed != null) {
            if (read(key) == null) changes[key] = seed.background.preference
            if (read("$key.launcher") == null) changes["$key.launcher"] = seed.launcher.id
            if (read("$key.balloons") == null) changes["$key.balloons"] = seed.balloons.id
        }
        val owned = before.owned + ids
        if (owned != before.owned || changes.isNotEmpty()) {
            changes["$key.owned"] = owned.joinToString(",")
            save(changes)
            return get(player)
        }
        return before
    }

    fun pictureSaved(player: PlayerName, previous: PlayerPicture, current: PlayerPicture) {
        merge(player, setOf(StoreCatalog.picture(previous).id, StoreCatalog.picture(current).id))
    }

    @Synchronized
    fun use(player: PlayerName, item: Item): Inventory {
        val before = get(player)
        if (item in before.selected) return before
        val after = before.equip(item)
        val key = player.key
        val selection = when (item) {
            is Item.Picture -> error("Save pictures through SharingSession.choose")
            is Item.Background -> key to item.preference
            is Item.Launcher -> "$key.launcher" to item.id
            is Item.Balloons -> "$key.balloons" to item.id
        }
        save(mapOf(selection, "$key.owned" to after.owned.joinToString(",")))
        return after
    }
}

internal fun PlayerInventory(preferences: SharedPreferences) =
    PlayerInventory({ preferences.getString(it, null) }) { changes ->
        val editor = preferences.edit()
        changes.forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
    }
