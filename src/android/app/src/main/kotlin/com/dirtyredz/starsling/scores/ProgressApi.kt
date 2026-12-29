package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.gameplay.game.Difficulty
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.store.Category
import com.dirtyredz.starsling.store.StoreCatalog
import org.json.JSONArray
import org.json.JSONObject

internal val sharedItems = Category.entries.flatMap(StoreCatalog::items).map { it.id }.toSet()
internal val sharedLevelLimit = Difficulty.highestStart(maxSharedScore)

data class SharedProgress(val reachedLevel: Int, val ownedIds: Set<String>)

internal fun JSONObject.progress(): SharedProgress? {
    val level = opt("reachedLevel") as? Int ?: return null
    val ids = optJSONArray("ownedIds") ?: return null
    if (level !in 1..sharedLevelLimit || ids.length() > sharedItems.size) return null
    val owned = mutableSetOf<String>()
    for (index in 0 until ids.length()) {
        val id = ids.opt(index) as? String ?: return null
        if (id !in sharedItems) return null
        owned.add(id)
    }
    return SharedProgress(level, owned)
}

internal class ProgressApi(private val http: WorkerTransport, private val token: String) {
    fun put(player: PlayerName, data: SharedProgress): SharedProgress {
        val body = JSONObject().put("name", player.display).put("reachedLevel", data.reachedLevel)
            .put("ownedIds", JSONArray(data.ownedIds.sorted()))
        val result = http.request("/v2/progress", token, "PUT", body)
        check(PlayerName.parse(result.getString("name"))?.key == player.key)
        return checkNotNull(result.progress())
    }
}
