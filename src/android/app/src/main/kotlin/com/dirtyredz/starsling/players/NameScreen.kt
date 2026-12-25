package com.dirtyredz.starsling.players

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.PlayerPictureArt
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.SettingsScreen

@Composable
fun NameScreen(model: GameViewModel, onTextInput: () -> Unit, boardMode: Boolean) {
    var input by rememberSaveable { mutableStateOf("") }
    var settings by rememberSaveable { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var editName by rememberSaveable { mutableStateOf<String?>(null) }
    if (settings) {
        // On the board, Back leaves for Family HQ, as everywhere else.
        BackHandler(!boardMode) { settings = false }
        SettingsScreen(boardMode) { settings = false }
        return
    }
    val player = PlayerName.parse(input)
    val editing = editName?.let { PlayerName.parse(it) }
    val cancel = {
        picking = false
        editName = null
    }
    val choosing = picking || editing != null
    BackHandler(!boardMode && choosing, onBack = cancel)
    val recent = model.recentPlayers
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    key(choosing) {
        Menu {
            if (!typing) Label(when {
                boardMode && picking -> "Pick a picture"
                choosing -> "Who’s playing?"
                else -> "Star Sling"
            }, if (choosing) 32 else 45, Gold, true)
            Panel(Modifier.fillMaxWidth()) {
                if (!picking) {
                    if (editing == null) Label("Who’s playing?", 25, title = true)
                    if (recent.isNotEmpty()) {
                        Label("Tap your name to play", 16)
                        RecentPlayers(recent, model) { editName = it.display }
                    }
                }
                when {
                    editing != null -> PicturePicker(model, editing, true, boardMode, cancel)
                    picking && player != null -> PicturePicker(model, player, false, boardMode, cancel)
                    else -> NameEntry(input, player, recent.isEmpty(), {
                        input = it
                        onTextInput()
                    }) { picking = true }
                }
            }
            if (!typing && !choosing) {
                Action("Family scores", Cream) { model.leaderboard() }
                Action("Settings", Cream) { settings = true }
            }
        }
    }
}

@Composable
private fun RecentPlayers(recent: List<PlayerName>, model: GameViewModel, edit: (PlayerName) -> Unit) {
    val zoom = LocalZoom.current
    val shape = RoundedCornerShape((18 * zoom).dp)
    val colors = listOf(Color(0xffffe5af), Color(0xffffdbeb), Color(0xffbdf8ee))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        recent.forEachIndexed { i, row ->
            Column(Modifier.weight(1f).clip(shape).background(colors[i]).border(2.dp, Plum, shape)) {
                Column(Modifier.fillMaxWidth().clickable { model.start(row) }.padding(vertical = (8 * zoom).dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerPictureArt(model.picture(row), 38)
                    Label(row.display, 18, title = true)
                }
                Spacer(Modifier.fillMaxWidth().height(2.dp).background(Plum))
                Box(Modifier.fillMaxWidth().height((48 * zoom).dp)
                    .semantics { contentDescription = "Edit ${row.display}’s picture" }
                    .clickable { edit(row) }, contentAlignment = Alignment.Center) {
                    Label("Edit", 16)
                }
            }
        }
    }
}

@Composable
private fun NameEntry(input: String, player: PlayerName?, first: Boolean, change: (String) -> Unit, next: () -> Unit) {
    Label(if (first) "Type your first name" else "Or type your first name", 16)
    OutlinedTextField(input, change, Modifier.fillMaxWidth().heightIn(min = (56 * LocalZoom.current).dp),
        textStyle = TextStyle(color = Plum, fontSize = (19 * LocalZoom.current).sp),
        singleLine = true, isError = input.isNotEmpty() && player == null,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (player != null) next() }))
    if (input.isNotEmpty() && player == null) {
        Label("Use 1–24 letters. Hyphens and apostrophes go between letters.", 14, lines = 3)
    }
    Action("Pick a picture", enabled = player != null, onClick = next)
}
