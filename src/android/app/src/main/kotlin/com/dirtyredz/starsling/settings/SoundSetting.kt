package com.dirtyredz.starsling.settings

import android.content.Context
import android.content.SharedPreferences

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

private fun Context.audioPreferences() = getSharedPreferences("settings", Context.MODE_PRIVATE)

internal fun observeAudioChoice(context: Context, choice: AudioChoice, changed: (Boolean) -> Unit): () -> Unit {
    val preferences = context.audioPreferences()
    val setting = SoundSetting(context, choice)
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == choice.key || key == null) changed(setting.enabled)
    }
    preferences.registerOnSharedPreferenceChangeListener(listener)
    changed(setting.enabled)
    return { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
}

fun SoundSetting(context: Context, choice: AudioChoice): SoundSetting {
    val preferences = context.audioPreferences()
    return SoundSetting(choice, preferences::getBoolean) { key, value ->
        preferences.edit().putBoolean(key, value).apply()
    }
}
