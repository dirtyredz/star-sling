package com.dirtyredz.starsling.settings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.accounts.rememberAccountEntry
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.settings.update.rememberUpdateFlow

@Composable
fun SettingsScreen(model: GameViewModel, exitToBoard: (() -> Unit)?, canInstall: Boolean, guide: () -> Unit) {
    val boardMode = exitToBoard != null
    val context = LocalContext.current
    val updates = rememberUpdateFlow()
    val accountsOffered = rememberAccountEntry(model.board.state.online, boardMode)

    val inset = if (boardMode) 22.dp else 16.dp
    val gap = if (boardMode) 18.dp else 12.dp
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(inset), gap = gap) {
        MenuAction("How to play", icon = R.drawable.settings_book, click = guide)
        if (model.board.configured) {
            val onlineSettings = canInstall && model.screen !in listOf(Screen.Loading, Screen.Error)
            if (accountsOffered) {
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
        if (exitToBoard != null) MenuAction("Back to Family HQ", Cream, click = exitToBoard)
    }
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(inset), gap = gap) {
        Label("Star Sling", 24, title = true)
        Label("Version ${BuildConfig.VERSION_NAME}", lines = Int.MAX_VALUE)
        // The board is updated by hand.
        if (!boardMode) {
            if (!canInstall) Label("Finish your turn before installing an update.", 16, lines = Int.MAX_VALUE)
            if (updates.message.isNotEmpty()) Label(updates.message, 16, lines = Int.MAX_VALUE)
            MenuAction("Check for updates", enabled = !updates.busy) { updates.check() }
            updates.available?.let { tag ->
                MenuAction("Install update", enabled = canInstall && !updates.busy) { updates.install(tag) }
            }
        }
    }
}
