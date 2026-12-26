package com.dirtyredz.starsling.sharing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.play.*
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.session.*
import com.dirtyredz.starsling.settings.SharingControls
import kotlinx.coroutines.delay

val Lilac = Color(0xffe9e2ff)
val Coral = Color(0xffff999a)

@Composable
fun BoardTitle(text: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        for (index in 1 downTo 0) {
            Canvas(Modifier.size((34 * LocalZoom.current).dp)) {
                translate(center.x, center.y) {
                    scale(size.width / (2.2f * Difficulty.radius(index)), androidx.compose.ui.geometry.Offset.Zero) {
                        balloon(index)
                    }
                }
            }
            if (index == 1) Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Label(text, if (text == "Star Sling") 38 else 29, Gold, true, lines = 2)
            }
        }
    }
}

@Composable
private fun Rules() {
    Panel(Modifier.fillMaxWidth(), Lilac) {
        Label("Board rules & privacy", 21, title = true)
        Label("Members see nicknames, pictures and bests. Anyone can play any name, invite others and remove names.", 16, lines = 8)
        Label("Use nicknames only. Keep personal details out. Be kind. Hide or report unkind names.", 16, lines = 6)
        Label("Only share codes with people you trust.", 16, lines = 3)
    }
}

@Composable
private fun Join(board: SharingSession, onTextInput: () -> Unit) {
    var input by remember { mutableStateOf("") }
    val valid = Regex("[A-HJ-NP-Z2-9]{4}[- ]?[A-HJ-NP-Z2-9]{4}").matches(input)
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val submit: () -> Unit = {
        if (valid && !board.busy) {
            focus.clearFocus()
            board.checkCode(input)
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
        Label("Any member can invite you back. A code restores shared board data only.", 16, lines = 5)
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
fun NameControls(board: SharingSession, player: PlayerName) {
    var reporting by remember(player.key) { mutableStateOf(false) }
    if (!board.names.visible(player.key)) return
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.weight(1f)) {
            Action("Hide here", Lilac, !board.busy) { board.hide(player) }
        }
        if (board.names.reportable(player.key)) Box(Modifier.weight(1f)) {
            Action(if (reporting) "Cancel" else "Report", Cream, !board.busy) {
                board.message = ""
                reporting = !reporting
            }
        }
    }
    if (reporting && board.names.reportable(player.key)) {
        Label("Pick a reason to send your report.", 16, lines = 2)
        for (reason in Reason.entries) Action(reason.label, Lilac, !board.busy) {
            board.report(player, reason)
            reporting = false
        }
    }
}

@Composable
fun RestoreNames(board: SharingSession) {
    if (board.names.canUnhide) Action("Unhide all names", Lilac, !board.busy) { board.unhideAll() }
}

@Composable
fun BoardScreen(model: GameViewModel, onTextInput: () -> Unit, boardMode: Boolean) {
    val board = model.board
    val state = board.state
    val age = state.age
    var leaving by remember { mutableStateOf(false) }
    var removal by remember { mutableStateOf<PlayerName?>(null) }
    val target = removal?.takeIf { board.names.reportable(it.key) }
    val back: () -> Unit = {
        when {
            leaving -> leaving = false
            target != null -> removal = null
            board.checkedCode != null -> board.cancelCode()
            else -> model.back()
        }
    }
    key(leaving, target?.key, board.checkedCode != null) {
        Menu {
            BoardTitle(when {
                age == null -> "This device"
                leaving -> "Leave board"
                board.joined -> "Manage board"
                boardMode -> "Family sharing"
                else -> "Online options"
            })
            if (board.message.isNotEmpty()) Panel { Label(board.message, 16, lines = 4) }
            when {
                age == null -> Panel(Modifier.fillMaxWidth()) {
                    Label("How old is the person who usually uses this device?", 22, title = true, lines = 4)
                    for (choice in DeviceAge.entries) {
                        Action(choice.label, Lilac, !board.busy) { board.setAge(choice) }
                    }
                    Label("We keep this age group on this device. Adding a player won’t change it.", 16, lines = 4)
                    Action("Skip & play locally", enabled = !board.busy) { model.switchPlayer() }
                }
                !age.allowed -> Panel {
                    Label("Under 13 · this device", 22, title = true)
                    Label("Family sharing is unavailable. You can still play and save scores here.", 17, lines = 5)
                    Action("Play locally") { model.switchPlayer() }
                }
                else -> SharingControls(board, showSwitch = !leaving && target == null && board.checkedCode == null) {
                    when {
                        state.provisional -> Panel {
                            Label("Already played here?", 22, title = true)
                            Label("Check this device’s membership to open saved family scores.", 16, lines = 4)
                            Action("Check membership", enabled = !board.busy) { board.verifyUpgrade() }
                        }
                        !board.joined && state.membership.board != null ->
                            Action("Open family scores", enabled = !board.busy) { board.selectFamily(true, Screen.Scores) }
                        !board.joined && board.checkedCode == null -> {
                            Join(board, onTextInput)
                            Panel(Modifier.fillMaxWidth(), Lilac) {
                                Label("Play here instead", 21, title = true)
                                Label("Join to use an existing family player. You can use the same name here with a separate score and picture.", 16, lines = 6)
                                Action("Play locally", Cream, !board.busy) { model.switchPlayer() }
                            }
                        }
                        !state.membership.accepted || !board.joined -> {
                            Panel {
                                if (!board.joined) Label("Family · step 2 of 2", 16)
                                Label("Share with this board?", 23, title = true, lines = 2)
                                Label("Joining won’t merge players on this device.", 16, lines = 3)
                            }
                            Rules()
                            Action(if (board.joined) "Agree & share" else "Agree & join this board", enabled = !board.busy) {
                                if (board.joined) board.accept() else board.enter()
                            }
                            Action("Play on this device", Cream, !board.busy) {
                                board.cancelCode()
                                if (board.joined) board.selectFamily(false, Screen.Names) else model.switchPlayer()
                            }
                        }
                        leaving -> Panel {
                            Label("Leave on this device?", 23, title = true, lines = 2)
                            Label("This device will lose access to shared players. Unsent changes will be lost. Local players stay.", 16, lines = 6)
                            Label("The board continues for everyone else. Ask any member for a code to return.", 16, lines = 5)
                            Action("Leave board", Coral, !board.busy) { board.leave() }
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
                            Panel(Modifier.fillMaxWidth()) {
                                Label("Invite a device", 23, title = true)
                                board.invitation?.let { Code(it) }
                                Action("Make a new code", enabled = !board.busy) { board.invite() }
                                Label("A new code replaces the previous one. Every member has the same controls.", 15, lines = 4)
                            }
                            Rules()
                            Action("Leave board", Cream, !board.busy) { leaving = true }
                            Label("Manage names", 24, Gold, title = true)
                            RestoreNames(board)
                            for (row in model.scores) key(row.player.key) {
                                Panel(Modifier.fillMaxWidth()) {
                                    PlayerPictureArt(model.picture(row.player), 44)
                                    Label(row.player.display, 20, title = true, lines = 3)
                                    Label("Best " + row.score, 16)
                                    NameControls(board, row.player)
                                    if (board.names.reportable(row.player.key)) {
                                        Action("Remove from board", Coral, !board.busy) { removal = row.player }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (board.busy) Label("Working…", 16, Cream)
            Action("Back", Cream, !board.busy, back)
        }
    }
}
