package com.dirtyredz.starsling.players

import com.dirtyredz.starsling.players.profiles.saveMessage
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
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
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.pictures.*
import com.dirtyredz.starsling.scores.Sharing
import com.dirtyredz.starsling.settings.MenuTitle
import com.dirtyredz.starsling.sharing.Lilac

private enum class Page { Home, Add, Picture }

/** A joined board is managed from Family scores, so the main menu offers nothing for it. */
internal fun mainMenuBoardAction(enabled: Boolean, joined: Boolean, boardMode: Boolean) = when {
    !enabled -> "Board sharing is off"
    joined -> null
    boardMode -> "Join a family board"
    else -> "Online options"
}

@Composable
fun NameScreen(model: GameViewModel, onTextInput: () -> Unit, boardMode: Boolean) {
    val state = model.board.state
    key(boardMode, model.board.scoreHistory, state.active, state.pickedNamesOnly) {
        PlayerMenu(model, onTextInput, boardMode)
    }
}

@Composable
private fun PlayerMenu(model: GameViewModel, onTextInput: () -> Unit, boardMode: Boolean) {
    val board = model.board
    val origin = board.databaseScope
    val picked = board.state.pickedNamesOnly
    val recent = if (boardMode) model.recentPlayers.take(3) else emptyList()
    val selected = if (boardMode) null else model.player
    if (!boardMode && selected == null) {
        val initial = model.phoneDefault()
        if (initial != null) {
            LaunchedEffect(origin, board.busy) {
                if (origin.canSaveTo(board.databaseScope) && model.player == null) model.selectPlayer(initial)
            }
            return
        }
    }

    var page by rememberSaveable { mutableStateOf(Page.Home) }
    var input by rememberSaveable { mutableStateOf("") }
    var editName by rememberSaveable { mutableStateOf<String?>(null) }
    var changingPicture by rememberSaveable { mutableStateOf(false) }
    val typed = PlayerName.parse(input)
    val concealed = typed != null && !board.names.visible(typed.key)
    val player = typed?.takeIf(board::canPlay)
    val editing = editName?.let { PlayerName.parse(it) }?.takeIf { board.names.visible(it.key) }
    LaunchedEffect(concealed, editing?.key) {
        if (concealed) {
            input = ""
            if (page == Page.Picture) page = Page.Add
        }
        if (editing == null) editName = null
    }
    val edit: (PlayerName) -> Unit = {
        if (origin.canSaveTo(board.databaseScope) && board.canPlay(it)) editName = it.display
    }
    val cancel = {
        editName = null
        input = ""
        page = Page.Home
    }
    val picking = selected == null && page == Page.Picture
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    BackHandler(!boardMode && !model.settings.covered && (editing != null || picking || changingPicture)) {
        if (changingPicture) changingPicture = false else if (picking) page = Page.Add else cancel()
    }
    if (boardMode && board.joined && page == Page.Home && editing == null) {
        BoardPlayerList(model, add = { page = Page.Add }, edit = edit)
        return
    }
    Menu(page = if (changingPicture) "picture" else editing?.key ?: page) {
        if (changingPicture && selected != null) {
            EditPicture(model, selected, cancel = { changingPicture = false }) { picture ->
                changingPicture = false
                val id = model.personalId
                if (id == null) model.choosePicture(selected, picture, playNow = true)
                else model.saves?.edit(id) { it.copy(picture = picture) }
            }
            return@Menu
        }
        if (editing != null) {
            EditPicture(model, editing, cancel = { editName = null }) {
                model.choosePicture(editing, it, playNow = false)
            }
            return@Menu
        }
        if (!typing) {
            if (boardMode && picking) Label("Pick a picture", 32, Gold, true)
            else MenuTitle("Star Sling", (43 * LocalZoom.current).sp, Gold)
        }
        if (!boardMode && !board.joined && !typing && page == Page.Home) {
            model.saves?.let { saves ->
                val numbers = saves.numbers
                saves.players.forEach { saved ->
                    key(saved.localId) {
                        Panel(Modifier.fillMaxWidth()) {
                            var editingPicture by remember { mutableStateOf(false) }
                            val data = saved.data
                            PlayerPictureArt(data.portrait, 56)
                            Label("Account ${numbers.of(saved)} · Level ${data.level} · Best ${data.best}", 16, lines = 2)
                            Label(saved.saveMessage(), 15, lines = 3)
                            Action("Play as ${data.label} · Account ${numbers.of(saved)}") { model.selectPersonal(saved.localId) }
                            if (editingPicture) {
                                PictureGrid(data.portrait) { picture ->
                                    saves.edit(saved.localId) { it.copy(picture = picture) }
                                    editingPicture = false
                                }
                            }
                            PhoneLink(if (editingPicture) "Cancel" else "Edit picture") {
                                editingPicture = !editingPicture
                            }
                        }
                    }
                }
            }
        }
        if (selected != null) {
            if (model.personalId != null) PhoneLink("This phone only", model::switchPlayer)
            else if (!board.joined && model.saves?.players?.isNotEmpty() == true) Label("This phone only", 16)
            Notices(model)
            PhonePlayerHome(model, selected) { changingPicture = true }
        } else Panel(Modifier.fillMaxWidth()) {
            when {
                picking && player != null -> PicturePicker(model, player, boardMode,
                    edit = { page = Page.Add }, cancel = cancel)
                else -> {
                    if (!boardMode) Notices(model)
                    if (!boardMode && board.joined && !typing) {
                        Action("Pick a family player", Lilac) { model.leaderboard() }
                        Label("or", 16)
                    }
                    Label(when {
                        picked -> "Pick a picture name"
                        board.joined -> "Pick a nickname"
                        else -> "Who’s playing?"
                    }, 25, title = true)
                    if (boardMode) {
                        Notices(model, showFamily = board.joined && !typing) { page = Page.Home }
                        if (!typing && recent.isNotEmpty()) {
                            Label("Tap your player for Store & Play", 16)
                            RecentPlayers(recent, model, edit = edit)
                        }
                    }
                    if (picked) PickedName(model, boardMode)
                    else NameEntry(if (concealed) "" else input, player, !boardMode || recent.isEmpty(), board.joined, {
                        input = it
                        onTextInput()
                    }) {
                        if (player != null && board.canPlay(player)) page = Page.Picture
                    }
                }
            }
        }
        if (!typing && (!boardMode || !picking)) {
            if (!board.joined && board.configured && (boardMode || model.saves?.players.isNullOrEmpty())) Label(if (boardMode) "Play on this board" else "Play offline. Scores stay here.", 16, Cream, lines = 2)
            Action(model.board.title, Cream) { model.leaderboard() }
            val boardAction = mainMenuBoardAction(board.state.enabled, board.joined, boardMode)
            if (board.configured && boardAction != null) Action(boardAction, Cream) { model.boards() }
        }
    }
}

@Composable
private fun Notices(model: GameViewModel, showFamily: Boolean = false, family: () -> Unit = {}) {
    val board = model.board
    if (board.message.isNotBlank()) Label(board.message, 15, lines = 3)
    if (board.joined && !board.state.membership.accepted) {
        Action("Review board terms") { model.boards() }
        Label("Accept before sharing scores or pictures.", 14, lines = 2)
    }
    if (showFamily) Action("Pick a family player", Lilac, onClick = family)
    when (model.sharing) {
        Sharing.Full -> {
            Label("Board full · All 32 spots are taken.", 16, lines = 2)
            Action("Play an existing name") { model.leaderboard() }
        }
        Sharing.Invalid -> Label("That name isn’t allowed.", 16)
        Sharing.Removed -> Label("A name was removed.", 16)
        else -> Unit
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
