package com.dirtyredz.starsling.settings

import androidx.activity.compose.BackHandler
import com.dirtyredz.starsling.settings.update.UpdateHost
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.accounts.AccountScreen
import com.dirtyredz.starsling.session.*

@Composable
fun SettingsHost(model: GameViewModel, exitToBoard: (() -> Unit)?, game: @Composable (() -> Unit) -> Unit) {
    val focus = LocalFocusManager.current
    val board = exitToBoard != null
    val route = model.settings.forWindow(board, model.board.configured)
    if (!board) UpdateHost(model)
    val back = { model.settings = route.back() }
    Layer(!route.covered) {
        game {
            focus.clearFocus(force = true)
            model.settings = model.settings.open()
        }
    }
    if (route.covered) {
        Layer(route == SettingsRoute.Settings) {
            TitledMenu("Settings", back, board) {
                SettingsScreen(model, exitToBoard, route.canInstall(model.screen)) {
                    model.settings = SettingsRoute.HowToPlay
                }
            }
        }
        if (route == SettingsRoute.Account) {
            AccountScreen(model, back)
        }
        if (route == SettingsRoute.HowToPlay) {
            MenuPage(exitToBoard, back, guide = true) { HowToPlayScreen(board) }
        }
    }
    // BoardScreen decides phone Back for its own page.
    BackHandler(board || route.covered || model.screen !in listOf(Screen.Names, Screen.Boards)) {
        when (route.systemBack(board)) {
            BackTarget.Board -> exitToBoard?.invoke()
            BackTarget.Settings -> back()
            BackTarget.Game -> model.back()
        }
    }
}

// Keep remembered forms and scroll positions, but only place the interactive page.
@Composable
private fun Layer(visible: Boolean, content: @Composable () -> Unit) {
    val hidden = if (visible) Modifier else Modifier.clearAndSetSemantics { }
        .focusProperties { canFocus = false }
    Box(hidden.fillMaxSize().layout { measurable, constraints ->
        val page = measurable.measure(constraints)
        layout(page.width, page.height) { if (visible) page.place(0, 0) }
    }) { content() }
}

@Composable
fun MenuPage(exitToBoard: (() -> Unit)?, navigate: () -> Unit, guide: Boolean = false,
             back: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val target = if (exitToBoard == null) 48.dp else 64.dp
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = when {
                exitToBoard != null -> Arrangement.SpaceBetween
                guide -> Arrangement.Start
                else -> Arrangement.End
            },
            verticalAlignment = Alignment.CenterVertically) {
            if (exitToBoard != null) {
                Box(Modifier.weight(1f, fill = false)) {
                    if (back != null) MenuControl("Back", R.drawable.menu_back, true, Gold, click = back)
                    else HeaderButton("Back to Family HQ", target, exitToBoard)
                }
            }
            if (exitToBoard != null) Spacer(Modifier.width(6.dp))
            BoxWithConstraints(Modifier.weight(1f, fill = false)) {
                val compact = maxWidth < (130 * LocalZoom.current).dp
                if (guide) HeaderButton("←  Back to Settings", target, navigate)
                else HeaderButton(if (compact) "⚙" else "⚙  Settings", target, navigate)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun HeaderButton(label: String, target: Dp, click: () -> Unit) {
    Button(click, Modifier.sizeIn(minWidth = target, minHeight = target),
        border = BorderStroke(3.dp, Plum), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Cream)) {
        Box(Modifier.clearAndSetSemantics { contentDescription = if (label == "⚙") "Settings" else label.substringAfter("  ") }) {
            Label(label, 16, title = true, lines = 2)
        }
    }
}
