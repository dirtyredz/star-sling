package com.dirtyredz.starsling.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.dirtyredz.starsling.*
import kotlinx.coroutines.*

@Composable
fun SettingsScreen(boardMode: Boolean, back: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updater = remember(context) { ReleaseUpdater(context) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var available by remember { mutableStateOf<String?>(null) }
    val sound = remember(context) { SoundSetting(context) }
    var soundOn by remember { mutableStateOf(sound.enabled) }

    Menu {
        Label("Settings", 36, Gold, true)
        Panel(Modifier.fillMaxWidth()) {
            Label("Star Sling", 24, title = true)
            Label("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            Action(if (soundOn) "Sound: On" else "Sound: Off", Cream) {
                soundOn = !soundOn
                sound.enabled = soundOn
            }
            // The board is updated by hand.
            if (!boardMode) {
                if (message.isNotEmpty()) Label(message, 16, lines = 5)
                Action("Check for updates", enabled = !busy) {
                    busy = true
                    available = null
                    message = "Checking for updates..."
                    scope.launch {
                        try {
                            val tag = updater.check()
                            message = when {
                                tag == null -> "Updates are not available yet."
                                !newerRelease(tag, BuildConfig.VERSION_NAME) -> "You're up to date."
                                else -> {
                                    available = tag
                                    "Star Sling $tag is available."
                                }
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            message = "Couldn't check for updates. Try again later."
                        } finally {
                            busy = false
                        }
                    }
                }
                available?.let { tag ->
                    Action("Install update", enabled = !busy) {
                        busy = true
                        scope.launch {
                            try {
                                val installer = UpdateInstaller(context)
                                if (installer.ensurePermission()) {
                                    message = "Downloading and verifying..."
                                    installer.install(updater.download(tag))
                                    message = "Follow Android's instructions to finish."
                                } else {
                                    message = "Allow installs from Star Sling, then tap Install update again."
                                }
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                message = "Couldn't verify or install this update. Try again later."
                            } finally {
                                busy = false
                            }
                        }
                    }
                }
            }
        }
        Action("Back", Cream, onClick = back)
    }
}
