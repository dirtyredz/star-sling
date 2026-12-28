package com.dirtyredz.starsling.players.profiles

import com.dirtyredz.starsling.players.PlayerName
import android.content.Context

internal class PhonePlayerSettings(
    private val read: (String) -> String?,
    private val write: (String, String?) -> Unit
) {
    var showMore: Boolean
        get() = read("showMore") == "true"
        set(value) = write("showMore", value.toString())

    fun primary(suffix: String, players: List<PlayerName>): PlayerName? {
        val key = read("primary$suffix")
        return players.firstOrNull { it.key == key } ?: players.firstOrNull()
    }

    fun initialize(suffix: String, player: PlayerName?) {
        if (player != null && read("primary$suffix") == null) select(suffix, player)
    }

    fun select(suffix: String, player: PlayerName) = write("primary$suffix", player.key)

    fun clear(suffix: String) = write("primary$suffix", null)
}

internal fun PhonePlayerSettings(context: Context): PhonePlayerSettings {
    val prefs = context.getSharedPreferences("phonePlayers", Context.MODE_PRIVATE)
    return PhonePlayerSettings({ prefs.getString(it, null) }) { key, value ->
        prefs.edit().putString(key, value).apply()
    }
}
