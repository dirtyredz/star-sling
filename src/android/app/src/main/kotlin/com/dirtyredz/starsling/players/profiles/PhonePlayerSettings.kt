package com.dirtyredz.starsling.players.profiles

import com.dirtyredz.starsling.players.PlayerName
import android.content.Context
import com.dirtyredz.starsling.sharing.Installation
import com.dirtyredz.starsling.sharing.ScoreHistory

internal class PhonePlayerSettings(
    private val read: (String) -> String?,
    private val write: (String, String?) -> Unit
) {
    fun primary(suffix: String, players: List<PlayerName>): PlayerName? {
        val key = read("primary$suffix")
        return players.firstOrNull { it.key == key } ?: players.firstOrNull()
    }

    fun homePlayer(
        state: Installation, recent: List<PlayerName>, pictures: List<PlayerName>,
        scored: List<PlayerName>, progressKeys: Set<String>, eligible: (PlayerName) -> Boolean
    ): PlayerName? {
        if (state.active != null) return primary(state.preferenceSuffix, recent)
        val progress = progressKeys.mapNotNull { key ->
            // Some initials change identity when titlecased and lowercased again.
            PlayerName.parse(key.replaceFirstChar { it.titlecase() })?.takeIf { it.key == key }
                ?: PlayerName.parse(key)
        }
        val saved = (scored + pictures + progress).filter(eligible).distinctBy { it.key }
        val preferred = read("primary" + state.preferenceSuffix)
        (recent + saved).firstOrNull { it.key == preferred }?.let { return it }
        recent.firstOrNull()?.let { return it }
        val unscored = saved.filter { candidate -> scored.none { it.key == candidate.key } }
        unscored.singleOrNull()?.let { return it }

        // A provisional legacy database can later become the shared board-zero history.
        if (state.originalFamily && state.scoreHistory == ScoreHistory.Original) return null
        val solo = requireNotNull(PlayerName.parse("Player"))
        return saved.find { it.key == solo.key } ?: solo.takeIf(eligible)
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
