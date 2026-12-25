package com.dirtyredz.starsling.settings

import android.content.Context

enum class AudioChoice(val key: String) {
    Sound("sound"), Music("music")
}

class SoundSetting(
    private val choice: AudioChoice,
    private val read: (String, Boolean) -> Boolean,
    private val write: (String, Boolean) -> Unit
) {
    var enabled: Boolean
        get() = read(choice.key, true)
        set(value) = write(choice.key, value)
}

fun SoundSetting(context: Context, choice: AudioChoice): SoundSetting {
    val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    return SoundSetting(choice, preferences::getBoolean) { key, value ->
        preferences.edit().putBoolean(key, value).apply()
    }
}
