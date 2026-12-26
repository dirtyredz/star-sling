package com.dirtyredz.starsling.settings

import android.content.Context
import com.dirtyredz.starsling.play.Scene
import com.dirtyredz.starsling.players.PlayerName

internal class BackgroundSetting(
    private val read: (String) -> String?,
    private val write: (String, String) -> Unit
) {
    operator fun get(player: PlayerName): Scene {
        val name = read(player.key)
        return Scene.entries.firstOrNull { it.name == name } ?: Scene.SunsetClouds
    }

    operator fun set(player: PlayerName, scene: Scene) = write(player.key, scene.name)
}

internal fun BackgroundSetting(context: Context, suffix: String = ""): BackgroundSetting {
    val prefs = context.getSharedPreferences("backgrounds" + suffix, Context.MODE_PRIVATE)
    return BackgroundSetting({ prefs.getString(it, null) }) { key, value ->
        prefs.edit().putString(key, value).apply()
    }
}
