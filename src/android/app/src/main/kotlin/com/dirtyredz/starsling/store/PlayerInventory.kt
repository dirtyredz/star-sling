package com.dirtyredz.starsling.store

import android.content.Context
import com.dirtyredz.starsling.players.PlayerName

internal class Inventory(
    val background: Item.Background = StoreCatalog.sunset,
    val launcher: Item.Launcher = StoreCatalog.sling,
    val balloons: Item.Balloons = StoreCatalog.smiles,
    stored: Set<String> = emptySet()
) {
    val selected = listOf(background, launcher, balloons)
    val owned = stored + listOf(StoreCatalog.sunset.id, StoreCatalog.sling.id, StoreCatalog.smiles.id) +
        selected.map { it.id }
}

internal class PlayerInventory(
    private val read: (String) -> String?,
    private val save: (Map<String, String>) -> Unit
) {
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

    fun use(player: PlayerName, item: Item): Inventory {
        val before = get(player)
        if (item in before.selected) return before
        require(item.price == 0 || item.id in before.owned)
        // Include the previous scene before overwriting a pre-Store background.
        val key = player.key
        val selection = when (item) {
            is Item.Background -> key to item.preference
            is Item.Launcher -> "$key.launcher" to item.id
            is Item.Balloons -> "$key.balloons" to item.id
        }
        save(mapOf(selection, "$key.owned" to (before.owned + item.id).joinToString(",")))
        return get(player)
    }
}

internal fun PlayerInventory(context: Context, suffix: String): PlayerInventory {
    val prefs = context.getSharedPreferences("backgrounds" + suffix, Context.MODE_PRIVATE)
    return PlayerInventory({ prefs.getString(it, null) }) { changes ->
        val editor = prefs.edit()
        changes.forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
    }
}
