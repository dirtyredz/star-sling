package com.dirtyredz.starsling.sharing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.*
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.session.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.settings.MenuControl
import com.dirtyredz.starsling.settings.SharingControls
import com.dirtyredz.starsling.settings.TitledMenu
import kotlinx.coroutines.delay

val Lilac = Color(0xffe9e2ff)
val Coral = Color(0xffff999a)

@Composable
private fun Rules(picked: Boolean) {
    Panel(Modifier.fillMaxWidth(), Lilac) {
        Label("Board rules & privacy", 21, title = true)
        if (picked) Label("Pick a family player or a picture name. Names typed on this device stay here.", 16, lines = 4)
        Label("Members see names, pictures and bests. Anyone can play any name, invite others and remove names.", 16, lines = 8)
        Label((if (picked) "" else "Use a first name or nickname only. Keep other personal details out. ") + "Be kind.", 16, lines = 6)
        Label("Only share codes with people you trust.", 16, lines = 3)
    }
}

@Composable
private fun Join(model: GameViewModel, boardMode: Boolean, onTextInput: () -> Unit) {
    val board = model.board
    var input by remember { mutableStateOf("") }
    val valid = Regex("[A-HJ-NP-Z2-9]{4}[- ]?[A-HJ-NP-Z2-9]{4}").matches(input)
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val submit: () -> Unit = {
        if (valid && !board.busy) {
            focus.clearFocus()
            board.checkCode(input, model)
        }
    }
    Panel(Modifier.fillMaxWidth()) {
        Label("Family · step 1 of 2", 16)
        Label("Enter a member’s code", 22, title = true, lines = 2)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(input, {
                onTextInput()
                input = it.uppercase().take(9)
                board.message = ""
            }, Modifier.weight(2f), singleLine = true, enabled = !board.busy,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { submit() }))
        }
        Label("A code works once for 15 minutes.", 15, lines = 2)
        Action("Check code", enabled = valid && !board.busy, onClick = submit)
        Label(if (boardMode) "Any member can invite you back. A code restores shared board data only."
            else "After you join, you can review the players on this phone and bring them to Family.", 16, lines = 5)
    }
}

@Composable
private fun Code(invite: Invitation) {
    var seconds by remember(invite) { mutableLongStateOf(invite.expires - System.currentTimeMillis() / 1000) }
    LaunchedEffect(invite) {
        while (seconds > 0) {
            delay(1000)
            seconds = invite.expires - System.currentTimeMillis() / 1000
        }
    }
    if (seconds <= 0) Label("Code expired") else {
        Label("YOUR JOIN CODE", 15)
        Label(invite.code.chunked(4).joinToString(" "), 30, title = true)
        Label("One use · Expires in ${(seconds + 59) / 60} min", 16)
    }
}

@Composable
private fun ManagedName(model: GameViewModel, player: PlayerName, score: Int?, remove: () -> Unit) {
    val board = model.board
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PlayerPictureArt(model.picture(player), 34)
        Column(Modifier.weight(1f)) {
            Label(player.display, 16, lines = 2)
            if (score != null) Label("Best $score", 13)
        }
        if (board.names.onBoard(player.key)) Button(remove, Modifier.heightIn(min = 48.dp), enabled = !board.busy,
            border = BorderStroke(2.dp, Plum), contentPadding = PaddingValues(horizontal = 12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Coral)) {
            Label("Remove", 15)
        }
    }
}

internal enum class BoardBack { CancelLeave, CancelRemoval, CancelCode, ExitPage }

/** What Back does on the board page, for the header button and system Back alike. */
internal fun boardBack(leaving: Boolean, removing: Boolean, codeEntry: Boolean) = when {
    leaving -> BoardBack.CancelLeave
    removing -> BoardBack.CancelRemoval
    codeEntry -> BoardBack.CancelCode
    else -> BoardBack.ExitPage
}

@Composable
fun BoardScreen(
    model: GameViewModel, onTextInput: () -> Unit, exitToBoard: (() -> Unit)?, openSettings: () -> Unit
) {
    val boardMode = exitToBoard != null
    val board = model.board
    val state = board.state
    val age = state.age
    val child = age == DeviceAge.Under13
    var leaving by remember { mutableStateOf(false) }
    var removal by remember { mutableStateOf<PlayerName?>(null) }
    val target = removal?.takeIf { board.names.onBoard(it.key) }
    val step = boardBack(leaving, target != null, board.checkedCode != null)
    val back: () -> Unit = {
        when (step) {
            BoardBack.CancelLeave -> leaving = false
            BoardBack.CancelRemoval -> removal = null
            BoardBack.CancelCode -> board.cancelCode()
            BoardBack.ExitPage -> model.leaveBoards()
        }
    }
    // SettingsHost leaves this page's phone Back to this handler. The wall board's system Back still exits,
    // and a covering Settings page keeps its own Back.
    if (!boardMode && model.review == null && !model.settings.covered) {
        BackHandler { if (!board.busy) back() }
    }
    val review = model.review
    if (!boardMode && review != null) {
        val dismiss = { if (!board.busy) model.dismissReview() }
        if (!model.settings.covered) BackHandler(onBack = dismiss)
        TitledMenu("Family board", dismiss, false,
            actions = { MenuControl("Settings", R.drawable.menu_gear, false, click = openSettings) },
            page = review
        ) {
            DevicePlayerList(model, review, onTextInput)
        }
        return
    }
    val title = when {
        age == null -> "This device"
        leaving -> "Leave Family"
        board.joined -> "Manage board"
        boardMode -> "Family sharing"
        else -> "Online options"
    }
    TitledMenu(title, { if (!board.busy) back() }, boardMode,
        actions = { MenuControl("Settings", R.drawable.menu_gear, boardMode, click = openSettings) },
        page = Triple(leaving, target?.key, board.checkedCode != null)
    ) {
        if (board.message.isNotEmpty()) Panel { Label(board.message, 16, lines = 4) }
        when {
            age == null -> Panel(Modifier.fillMaxWidth()) {
                Label("How old is the person who usually uses this device?", 22, title = true, lines = 4)
                for (choice in DeviceAge.entries) {
                    Action(choice.label, Lilac, !board.busy) { board.setAge(choice) }
                }
                Label("This age group applies to everyone on this device.", 16, lines = 5)
                Action("Skip & play locally", enabled = !board.busy) { model.switchPlayer() }
            }
            else -> SharingControls(board, showSwitch = !leaving && target == null && board.checkedCode == null) {
                when {
                    state.provisional && board.checkedCode == null -> {
                        Panel {
                            Label("Already played here?", 22, title = true)
                            Label("Check this device’s membership to share its saved scores.", 16, lines = 4)
                            Action("Check membership", enabled = !board.busy) { board.verifyUpgrade(model) }
                        }
                        if (state.membership.board == null) Join(model, boardMode, onTextInput)
                    }
                    !board.joined && board.checkedCode == null -> {
                        Join(model, boardMode, onTextInput)
                        Panel(Modifier.fillMaxWidth(), Lilac) {
                            Label("Play here instead", 21, title = true)
                            Label(if (!boardMode) "Keep playing on this phone without sharing your scores."
                                else if (child) "Join to pick a picture name or play an existing family player. Names typed here stay here."
                                else "Join to use an existing family player. You can use the same name here with a separate score and picture.", 16, lines = 6)
                            Action("Play locally", Cream, !board.busy) { model.switchPlayer() }
                        }
                    }
                    !state.membership.accepted || !board.joined -> {
                        Panel {
                            if (!board.joined) Label("Family · step 2 of 2", 16)
                            Label("Share with this board?", 23, title = true, lines = 2)
                            if (boardMode) Label("Joining won’t merge players on this device.", 16, lines = 3)
                            else {
                                Label("After you join, review the players on this phone before sharing them.", 16, lines = 4)
                                Label("Everyone on the board can see the names, pictures and best scores you share.", 16, lines = 4)
                                Label(sharedGear, 16, lines = 4)
                            }
                        }
                        Rules(child)
                        Action(if (board.joined) "Agree & share" else "Agree & join this board", enabled = !board.busy) {
                            if (board.joined) board.accept() else board.enter(model)
                        }
                        Action(if (board.joined) "Not now" else "Play on this device", Cream, !board.busy) {
                            board.cancelCode()
                            model.switchPlayer()
                        }
                    }
                    leaving -> Panel {
                        Label("Leave Family on this device?", 23, title = true, lines = 2)
                        Label("This device will lose access to shared players. Unsent Family changes will be lost. Local players stay.", 16, lines = 6)
                        Label("The board continues for everyone else. Ask any member for a code to return.", 16, lines = 5)
                        Action("Leave Family", Coral, !board.busy) { board.leave() }
                        Action("Stay on board", Cream, !board.busy, back)
                    }
                    target != null -> Panel {
                        PlayerPictureArt(model.picture(target), 56)
                        Label("Remove " + target.display + "?", 23, title = true, lines = 3)
                        Label("This name, score and picture go away permanently for everyone, including unsent changes.", 16, lines = 6)
                        Action("Remove", Coral, !board.busy) {
                            board.remove(target)
                            removal = null
                        }
                        Action("Cancel", Cream, !board.busy, back)
                    }
                    else -> {
                        if (!boardMode) Action("Bring device players", enabled = !board.busy) {
                            board.requestReview(model)
                        }
                        if (state.canAddPlayer) AddFamilyPlayer(board, onTextInput)
                        Panel(Modifier.fillMaxWidth()) {
                            Label("Invite a device", 23, title = true)
                            board.invitation?.let { Code(it) }
                            Action("Make a new code", enabled = !board.busy) { board.invite() }
                            Label("A new code replaces the previous one. Every member can invite others.", 15, lines = 4)
                        }
                        Rules(child)
                        Action("Leave Family", Cream, !board.busy) { leaving = true }
                        Label("Manage names", 24, Gold, title = true)
                        val players = board.unscored.map { it to null } + model.scores.map { it.player to it.score }
                        if (players.isNotEmpty()) Panel(Modifier.fillMaxWidth(),
                            padding = PaddingValues(8.dp), gap = 0.dp) {
                            players.forEachIndexed { index, (player, score) ->
                                if (index > 0) HorizontalDivider(thickness = 2.dp, color = Plum.copy(alpha = .12f))
                                key(player.key) {
                                    ManagedName(model, player, score) { removal = player }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (board.busy) Label("Working…", 16, Cream)
    }
}
