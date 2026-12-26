package com.dirtyredz.starsling.sharing

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.PlayerPictureArt
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.session.GameViewModel

@Composable
fun UnscoredPlayer(model: GameViewModel, player: PlayerName, controls: @Composable () -> Unit = {}) {
    Panel(Modifier.fillMaxWidth()) {
        PlayerPictureArt(model.picture(player), 50)
        Label(player.display, 22, title = true, lines = 3)
        Action("Play as " + player.display, enabled = model.board.canPlay(player)) { model.start(player) }
        controls()
    }
}
