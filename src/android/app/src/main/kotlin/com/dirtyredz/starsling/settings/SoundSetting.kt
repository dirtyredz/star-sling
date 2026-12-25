package com.dirtyredz.starsling.settings

import android.content.Context

/** Sound on or off, remembered on this device. On until turned off. */
class SoundSetting(private val read: () -> Boolean, private val write: (Boolean) -> Unit) {
    var enabled: Boolean
        get() = read()
        set(value) = write(value)
}

fun SoundSetting(context: Context): SoundSetting {
    val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    return SoundSetting(
        read = { preferences.getBoolean("sound", true) },
        write = { preferences.edit().putBoolean("sound", it).apply() }
    )
}
