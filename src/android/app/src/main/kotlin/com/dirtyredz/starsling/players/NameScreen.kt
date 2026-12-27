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
import com.dirtyredz.starsling.scores.Sharing
import com.dirtyredz.starsling.sharing.Lilac
import com.dirtyredz.starsling.sharing.UnscoredPlayer
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.scores.standings

@Composable
fun NameScreen(model: GameViewModel, onTextInput: () -> Unit, boardMode: Boolean) {
    var input by rememberSaveable { mutableStateOf("") }
    var picking by rememberSaveable { mutableStateOf(false) }
    var editName by rememberSaveable { mutableStateOf<String?>(null) }
    val board = model.board
    val picked = board.state.pickedNamesOnly
    val typed = PlayerName.parse(input)
    val concealed = typed != null && !board.names.visible(typed.key)
    val player = typed?.takeIf(board::canPlay)
    val editing = editName?.let { PlayerName.parse(it) }?.takeIf { board.names.visible(it.key) }
    LaunchedEffect(concealed, editing?.key) {
        if (concealed) {
            input = ""
            picking = false
        }
        if (editing == null) editName = null
    }
    val cancel = {
        picking = false
        editName = null
    }
    val choosing = picking && !picked || editing != null
    BackHandler(!boardMode && !model.settings.covered && choosing, onBack = cancel)
    var adding by rememberSaveable { mutableStateOf(false) }
    val recent = model.recentPlayers
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    key(choosing) {
        Menu {
            if (editing != null) {
                EditPicture(model, editing, cancel)
                return@Menu
            }
            if (boardMode && board.joined && !adding && !picking) {
                Label("Who’s playing?", 32, Gold, true)
                Action(if (picked) "Pick a picture name" else "Add a nickname") { adding = true }
                Action("Family scores", Cream) { model.leaderboard() }
                Action("Manage board", Lilac) { model.boards() }
                for (name in board.unscored) UnscoredPlayer(model, name)
                for (row in model.scores.standings()) Panel(Modifier.fillMaxWidth()) {
                    PlayerPictureArt(model.picture(row.player), 50)
                    Label(row.player.display, 22, title = true, lines = 3)
                    Label("Level " + Difficulty.highestStart(row.score) + " · Best " + row.score, 17)
                    Action("Play as " + row.player.display, enabled = board.canPlay(row.player)) { model.start(row.player) }
                    Action("Edit picture", Lilac, !board.busy) { editName = row.player.display }
                }
                return@Menu
            }
            if (!typing) Label(when {
                boardMode && picking -> "Pick a picture"
                choosing -> "Who’s playing?"
                else -> "Star Sling"
            }, if (choosing) 32 else 45, Gold, true)
            Panel(Modifier.fillMaxWidth()) {
                if (!picking) {
                    Label(when {
                        picked -> "Pick a picture name"
                        board.joined -> "Pick a nickname"
                        else -> "Who’s playing?"
                    }, 25, title = true)
                    if (board.message.isNotBlank()) Label(board.message, 15, lines = 3)
                    if (board.joined && !board.state.membership.accepted) {
                        Action("Review board terms") { model.boards() }
                        Label("Accept before sharing scores or pictures.", 14, lines = 2)
                    }
                    if (board.joined && !typing) Action("Pick a family player", Lilac) {
                        if (boardMode) adding = false else model.leaderboard()
                    }
                    when (model.sharing) {
                        Sharing.Full -> {
                            Label("Board full · All 32 spots are taken.", 16, lines = 2)
                            Action("Play an existing name") { model.leaderboard() }
                        }
                        Sharing.Invalid -> Label("That name isn’t allowed.", 16)
                        Sharing.Removed -> Label("A name was removed.", 16)
                        else -> Unit
                    }
                    if (!typing && recent.isNotEmpty()) {
                        Label("Tap your name to play", 16)
                        RecentPlayers(recent, model) { editName = it.display }
                    }
                }
                when {
                    picked -> PickedName(model)
                    picking && player != null -> PicturePicker(model, player, boardMode, cancel)
                    else -> NameEntry(if (concealed) "" else input, player, recent.isEmpty(), board.joined, {
                        input = it
                        onTextInput()
                    }) { picking = true }
                }
            }
            if (!typing && !choosing) {
                if (!board.joined && board.configured) Label(if (boardMode) "Play on this board" else "Play offline. Scores stay here.", 16, Cream, lines = 2)
                Action(model.board.title, Cream) { model.leaderboard() }
                if (board.configured) Action(when {
                    !board.state.enabled -> "Board sharing is off"
                    board.joined -> "Manage board"
                    boardMode -> "Join a family board"
                    else -> "Online options"
                }, Cream) { model.boards() }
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
private fun NameEntry(input: String, player: PlayerName?, first: Boolean, shared: Boolean, change: (String) -> Unit, next: () -> Unit) {
    Label(if (shared) "One word · No last name or numbers" else if (first) "Type your first name" else "Or type your first name", 16)
    OutlinedTextField(input, change, Modifier.fillMaxWidth().heightIn(min = (56 * LocalZoom.current).dp),
        textStyle = TextStyle(color = Plum, fontSize = (19 * LocalZoom.current).sp),
        singleLine = true, isError = input.isNotEmpty() && player == null,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (player != null) next() }))
    if (input.isNotEmpty() && player == null) {
        Label(if (shared) "That name isn’t allowed. Try another nickname." else "Use 1–24 letters. Hyphens and apostrophes go between letters.", 14, lines = 3)
    }
    Action("Pick a picture", enabled = player != null, onClick = next)
}
