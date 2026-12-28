package com.dirtyredz.starsling.settings.update

import androidx.compose.runtime.*
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.settings.SettingsRoute
import java.io.File
import kotlinx.coroutines.*

internal sealed interface UpdateState
internal data class Idle(val message: String = "") : UpdateState
internal data object Checking : UpdateState
internal data class Offered(val tag: String, val retry: Boolean = false) : UpdateState
internal sealed interface Transfer : UpdateState
internal data class Downloading(val bytes: Long = 0, val total: Long? = null) : Transfer
internal data object Verifying : Transfer
internal data class Ready(
    val file: File,
    val message: String = "Update verified.",
    val size: Long = file.length(),
    val modified: Long = file.lastModified()
) : UpdateState
internal data class Permission(val ready: Ready) : UpdateState
internal data class Installing(val ready: Ready) : UpdateState

internal interface Installer {
    fun allowed(): Boolean
    fun requestPermission()
    fun install(file: File)
}

internal class UpdateFlow(
    private val scope: CoroutineScope,
    private val latest: suspend () -> String?,
    private val downloadApk: suspend (String, (Transfer) -> Unit) -> File
) {
    var state by mutableStateOf<UpdateState>(Idle())
        private set
    private var job: Job? = null
    /** The phone window that started the update. Only its Settings may cancel it while it lives. */
    private var owner: Any? = null

    fun restoreSettings(route: SettingsRoute, screen: Screen): SettingsRoute {
        if (route.covered || !SettingsRoute.Settings.canInstall(screen)) return route
        return when (state) {
            is Transfer, is Ready, is Permission, is Installing -> SettingsRoute.Settings
            else -> route
        }
    }

    fun close(window: Any) {
        if (owner != null && owner !== window) return
        owner = null
        job?.cancel()
        job = null
        state = Idle()
    }

    fun release(window: Any) {
        if (owner === window) owner = null
    }

    fun check(window: Any) {
        if (state !is Idle && state !is Offered && state !is Ready) return
        owner = window
        state = Checking
        job = scope.launch {
            try {
                val tag = latest()
                ensureActive()
                state = when {
                    tag == null -> Idle("Updates are not available yet.")
                    !newerRelease(tag, BuildConfig.VERSION_NAME) -> Idle("You're up to date.")
                    else -> Offered(tag)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                ensureActive()
                state = Idle("Couldn't check for updates. Try again later.")
            }
        }
    }

    fun download(window: Any) {
        val offer = state as? Offered ?: return
        owner = window
        state = Downloading()
        job = scope.launch {
            try {
                val file = downloadApk(offer.tag) { if (isActive) state = it }
                ensureActive()
                state = Ready(file)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                ensureActive()
                state = if (state == Verifying) Idle("Update rejected. Check for updates again.")
                    else offer.copy(retry = true)
            }
        }
    }

    fun install(installer: Installer) {
        val ready = state as? Ready ?: return
        handOff(ready, installer, request = true)
    }

    fun permissionReturned(installer: Installer, eligible: Boolean) {
        val pending = state as? Permission ?: return
        if (eligible) handOff(pending.ready, installer, request = false)
        else state = pending.ready
    }

    fun installerReturned() {
        val pending = state as? Installing ?: return
        state = pending.ready
    }

    private fun handOff(ready: Ready, installer: Installer, request: Boolean) {
        val file = ready.file
        if (!file.isFile || file.length() != ready.size || file.lastModified() != ready.modified) {
            state = Idle("Update file changed or missing. Check for updates again.")
            return
        }
        try {
            when {
                installer.allowed() -> {
                    state = Installing(ready)
                    installer.install(file)
                }
                request -> {
                    state = Permission(ready)
                    installer.requestPermission()
                }
                else -> state = ready.copy(message = "Allow installs from Star Sling to continue.")
            }
        } catch (_: Exception) {
            state = ready.copy(message = "Couldn't open Android setup. Try again.")
        }
    }
}
