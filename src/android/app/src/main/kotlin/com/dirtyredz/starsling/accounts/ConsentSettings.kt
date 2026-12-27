package com.dirtyredz.starsling.accounts

import android.content.Context
import androidx.compose.runtime.*
import com.dirtyredz.gameservices.accounts.Consent
import com.dirtyredz.gameservices.sharing.DeviceAge as Age
import com.dirtyredz.starsling.sharing.DeviceAge
import com.dirtyredz.starsling.sharing.Installation

internal fun Installation.accountAge(): Age? = when {
    !online -> null
    age == DeviceAge.Adult -> Age.Adult
    age == DeviceAge.Teen -> Age.Teen
    age == DeviceAge.Under13 && !provisional && membership.board != null && membership.accepted -> Age.Under13
    else -> null
}

internal enum class Permission { Off, Enabling, On, Disabling }

internal class ConsentSettings(
    initial: Installation,
    saved: Permission = Permission.Off,
    private val persist: (Permission) -> Unit = {}
) {
    var age by mutableStateOf(initial.accountAge())
        private set
    var permission by mutableStateOf(saved)
        private set
    var generation by mutableIntStateOf(0)
        private set
    val enabled get() = permission == Permission.On || permission == Permission.Enabling
    val consent get() = Consent(age, age != null && enabled, world = false)

    fun device(next: Installation) {
        val band = next.accountAge()
        if (age == band) return
        change(false)
        age = band
        generation++
    }

    fun change(allow: Boolean) {
        if (enabled == allow || allow && age == null) return
        update(if (allow) Permission.Enabling else Permission.Disabling)
        generation++
    }

    fun acknowledged() = update(if (enabled) Permission.On else Permission.Off)

    private fun update(next: Permission) {
        persist(next)
        permission = next
    }

    companion object {
        fun open(context: Context, initial: Installation): ConsentSettings {
            val prefs = context.getSharedPreferences("account-consent", Context.MODE_PRIVATE)
            val saved = Permission.entries.find { it.name == prefs.getString("saving", null) }
            return ConsentSettings(initial, saved ?: Permission.Off) {
                prefs.edit().putString("saving", it.name).apply()
            }
        }
    }
}
