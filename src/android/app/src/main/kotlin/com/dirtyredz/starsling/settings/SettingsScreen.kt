package com.dirtyredz.starsling.settings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.accounts.AccountProbe
import com.dirtyredz.starsling.accounts.showAccountEntry
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.Screen
import kotlinx.coroutines.*

@Composable
fun SettingsScreen(model: GameViewModel, boardMode: Boolean, canInstall: Boolean, guide: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updater = remember(context) { ReleaseUpdater(context) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var available by remember { mutableStateOf<String?>(null) }
    var accountsOffered by remember { mutableStateOf(false) }
    // Asked on each visit to Settings while online. The wall board has no account entry.
    val online = model.board.state.online
    LaunchedEffect(online) {
        if (!boardMode) accountsOffered = AccountProbe(BuildConfig.SCORE_BASE).available(online)
    }

    val inset = if (boardMode) 22.dp else 16.dp
    val gap = if (boardMode) 18.dp else 12.dp
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(inset), gap = gap) {
        MenuAction("How to play", icon = R.drawable.settings_book, click = guide)
        if (model.board.configured) {
            val onlineSettings = canInstall && model.screen !in listOf(Screen.Loading, Screen.Error)
            if (showAccountEntry(boardMode, accountsOffered)) {
                MenuAction("Account & recovery", Cream, enabled = onlineSettings) {
                    model.settings = SettingsRoute.Account
                }
            }
            MenuAction("Score sharing", Cream, enabled = onlineSettings) {
                if (model.screen == Screen.Boards) model.settings = SettingsRoute.Closed
                else model.boards()
            }
        }
        for (choice in AudioChoice.entries) {
            val setting = remember(context, choice) { SoundSetting(context, choice) }
            var enabled by remember(setting) { mutableStateOf(setting.enabled) }
            val icon = when (choice) {
                AudioChoice.Sound -> R.drawable.settings_speaker
                AudioChoice.Music -> R.drawable.settings_notes
            }
            MenuAction("${choice.name}: ${if (enabled) "On" else "Off"}", Cream, icon) {
                enabled = !enabled
                setting.enabled = enabled
            }
        }
    }
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(inset), gap = gap) {
        Label("Star Sling", 24, title = true)
        Label("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", lines = Int.MAX_VALUE)
        // The board is updated by hand.
        if (!boardMode) {
            if (!canInstall) Label("Finish your turn before installing an update.", 16, lines = Int.MAX_VALUE)
            if (message.isNotEmpty()) Label(message, 16, lines = Int.MAX_VALUE)
            MenuAction("Check for updates", enabled = !busy) {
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
                MenuAction("Install update", enabled = canInstall && !busy) {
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
