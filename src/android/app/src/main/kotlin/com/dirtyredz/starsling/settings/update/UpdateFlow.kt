package com.dirtyredz.starsling.settings.update

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.dirtyredz.starsling.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** What the Settings screen shows and does about updates. Work stops when the screen closes. */
@Stable
class UpdateFlow(private val context: Context, private val scope: CoroutineScope) {
    private val updater = ReleaseUpdater(context)
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
        private set
    var available by mutableStateOf<String?>(null)
        private set

    fun check() {
        available = null
        message = "Checking for updates..."
        attempt("Couldn't check for updates. Try again later.") {
            val tag = updater.check()
            message = when {
                tag == null -> "Updates are not available yet."
                !newerRelease(tag, BuildConfig.VERSION_NAME) -> "You're up to date."
                else -> {
                    available = tag
                    "Star Sling $tag is available."
                }
            }
        }
    }

    fun install(tag: String) = attempt("Couldn't verify or install this update. Try again later.") {
        val installer = UpdateInstaller(context)
        if (installer.ensurePermission()) {
            message = "Downloading and verifying..."
            installer.install(updater.download(tag))
            message = "Follow Android's instructions to finish."
        } else {
            message = "Allow installs from Star Sling, then tap Install update again."
        }
    }

    private fun attempt(failure: String, action: suspend () -> Unit) {
        busy = true
        scope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                message = failure
            } finally {
                busy = false
            }
        }
    }
}

@Composable
fun rememberUpdateFlow(): UpdateFlow {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return remember(context, scope) { UpdateFlow(context, scope) }
}
