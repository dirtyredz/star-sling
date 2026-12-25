package com.dirtyredz.starsling.players

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.*
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.SettingsScreen

@Composable
fun NameScreen(model: GameViewModel, onTextInput: () -> Unit, boardMode: Boolean) {
    var input by rememberSaveable { mutableStateOf("") }
    var settings by rememberSaveable { mutableStateOf(false) }
    if (!boardMode && settings) {
        BackHandler { settings = false }
        SettingsScreen { settings = false }
        return
    }
    val player = PlayerName.parse(input)
    val recent = model.recentPlayers
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Menu {
        if (!typing) Label("Star Sling", 45, Gold, true)
        Panel(Modifier.fillMaxWidth()) {
            Label("Who’s playing?", 25, title = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                recent.forEachIndexed { i, row ->
                    Panel(Modifier.weight(1f).clickable { model.start(row) },
                        listOf(Cream, jewels[0], jewels[1])[i]) {
                        Animal(row.key, 38)
                        Label(row.display, 14)
                    }
                }
            }
            Label(if (recent.isEmpty()) "Type your first name" else "Or type your first name", 16)
            OutlinedTextField(input, { input = it; onTextInput() }, Modifier.fillMaxWidth().heightIn(min = (56 * LocalZoom.current).dp),
                textStyle = TextStyle(color = Plum, fontSize = (19 * LocalZoom.current).sp),
                singleLine = true, isError = input.isNotEmpty() && player == null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { player?.let(model::start) }))
            if (input.isNotEmpty() && player == null) {
                Label("Use 1–24 letters. Hyphens and apostrophes go between letters.", 14, lines = 3)
            }
            Label("Same first name? You share a score.", 14, lines = 2)
            Action("Let’s play", enabled = player != null) { player?.let(model::start) }
        }
        if (!typing) Action("Family scores", Cream) { model.leaderboard() }
        if (!typing && !boardMode) Action("Settings", Cream) { settings = true }
    }
}
