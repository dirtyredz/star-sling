package com.dirtyredz.starsling.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import kotlinx.coroutines.*

@Composable
fun SettingsScreen(boardMode: Boolean, canInstall: Boolean, guide: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updater = remember(context) { ReleaseUpdater(context) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var available by remember { mutableStateOf<String?>(null) }

    Menu {
        Label("Settings", 36, Gold, true)
        Panel(Modifier.fillMaxWidth()) {
            SettingsAction("How to play", R.drawable.settings_book, Gold, guide)
            for (choice in AudioChoice.entries) {
                val setting = remember(context, choice) { SoundSetting(context, choice) }
                var enabled by remember(setting) { mutableStateOf(setting.enabled) }
                val icon = when (choice) {
                    AudioChoice.Sound -> R.drawable.settings_speaker
                    AudioChoice.Music -> R.drawable.settings_notes
                }
                SettingsAction("${choice.name}: ${if (enabled) "On" else "Off"}", icon, Cream) {
                    enabled = !enabled
                    setting.enabled = enabled
                }
            }
        }
        Panel(Modifier.fillMaxWidth()) {
            Label("Star Sling", 24, title = true)
            Label("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            // The board is updated by hand.
            if (!boardMode) {
                if (!canInstall) Label("Finish your turn before installing an update.", 16, lines = 3)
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
                    Action("Install update", enabled = canInstall && !busy) {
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
    }
}

@Composable
private fun SettingsAction(text: String, icon: Int, color: Color, click: () -> Unit) {
    val zoom = LocalZoom.current
    Button(click, Modifier.fillMaxWidth().heightIn(min = (56 * zoom).dp),
        contentPadding = PaddingValues(horizontal = (14 * zoom).dp, vertical = 8.dp),
        border = BorderStroke(3.dp, Plum), colors = ButtonDefaults.buttonColors(containerColor = color)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(painterResource(icon), null, Modifier.align(Alignment.CenterStart).size((24 * zoom).dp))
            Box(Modifier.padding(horizontal = (26 * zoom).dp)) { Label(text, 19, title = true, lines = 2) }
        }
    }
}
