package com.dirtyredz.starsling.players

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.players.pictures.*
import com.dirtyredz.starsling.session.GameViewModel

/** Name entry for an under-13 device on a family board: the picture's name is the player's name. */
@Composable
fun PickedName(model: GameViewModel, boardMode: Boolean) {
    var choice by rememberSaveable { mutableStateOf<Int?>(null) }
    val selected = PlayerPicture.fromId(choice)
    val player = selected?.let { PlayerName.parse(it.sharedName) }
    Label("Your name is picked, not typed. Tap a picture.", 16, lines = 3)
    if (boardMode) PictureGrid(selected) { choice = it.id }
    else PagedPictures(selected) { choice = it.id }
    if (player != null) {
        if (boardMode || model.board.names.visible(player.key)) Label(player.display, 22, title = true)
        Label(if (model.board.canPlay(player)) "Everyone here shares this score and picture."
            else "That name can’t be played here. Pick another.", 14, lines = 3)
    }
    Action("Let’s play", enabled = player != null && model.board.canPlay(player)) {
        model.startPicked(requireNotNull(player), requireNotNull(selected))
    }
}
