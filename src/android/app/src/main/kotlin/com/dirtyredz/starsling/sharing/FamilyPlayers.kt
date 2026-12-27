package com.dirtyredz.starsling.sharing

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.Modifier
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.PlayerPictureArt
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.allowedOn
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.SharingSession

@Composable
fun UnscoredPlayer(model: GameViewModel, player: PlayerName, controls: @Composable () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        PlayerPictureArt(model.picture(player), 50)
        Label(player.display, 22, title = true, lines = 3)
        Action("Play as " + player.display, enabled = model.board.canPlay(player)) { model.selectPlayer(player) }
        controls()
    }
}

@Composable
fun AddFamilyPlayer(board: SharingSession, onTextInput: () -> Unit) {
    val origin = board.databaseScope
    var input by remember(origin) { mutableStateOf("") }
    var feedback by remember(origin) { mutableStateOf("") }
    val player = PlayerName.parse(input)?.takeIf { it.allowedOn(1L, existing = false) }
    val focus = LocalFocusManager.current
    val submit: () -> Unit = {
        if (player != null && !board.busy) {
            focus.clearFocus()
            feedback = ""
            board.addPlayer(origin, player) { error ->
                if (error == null) input = ""
                feedback = error ?: "Saved. Pick this player in Family scores or add another."
            }
        }
    }
    Panel(Modifier.fillMaxWidth()) {
        Label("Add family player", 23, title = true, lines = 2)
        Label("Use 2–12 Latin letters, with no spaces. Everyone on the board can play this name.", 16, lines = 5)
        OutlinedTextField(
            value = input,
            onValueChange = {
                onTextInput()
                feedback = ""
                input = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = { androidx.compose.material3.Text("First name or nickname") },
            singleLine = true,
            enabled = !board.busy,
            isError = input.isNotEmpty() && player == null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() })
        )
        if (input.isNotEmpty() && player == null) Label("Try a different name with 2–12 letters.", 15, lines = 3)
        if (feedback.isNotEmpty()) Label(feedback, 16, lines = 5)
        Action("Add player", enabled = !board.busy && player != null, onClick = submit)
    }
}
