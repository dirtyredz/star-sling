package com.dirtyredz.starsling.gameplay.results

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.*
import com.dirtyredz.starsling.players.profiles.saveMessage
import com.dirtyredz.starsling.scores.Sharing
import com.dirtyredz.starsling.scores.maxSharedScore
import com.dirtyredz.starsling.scores.rank
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.MenuTitle

@Composable
fun ResultScreen(model: GameViewModel, boardMode: Boolean) {
    val player = requireNotNull(model.player)
    Menu {
        PlayerPictureArt(model.picture(player), 88)
        MenuTitle("Game complete!", (36 * LocalZoom.current).sp, Gold)
        Panel(Modifier.fillMaxWidth()) {
            Label("${player.display}’s score", 24, title = true, lines = 2)
            Label("★ ${model.run.score} ★", 52, jewels[0], true)
            Label("Total balloons popped", 16, lines = 2)
            if (model.run.score > maxSharedScore) Label("Above the sharing limit · Saved locally", 16, lines = 2)
            if (model.improved) Label("★ New personal best! ★", 21, jewels[0], true)
            Label("Your best    ${model.best}")
            val saved = model.personal
            if (saved != null) {
                Label(saved.saveMessage(), 16, lines = 3)
                return@Panel
            }
            val pending = model.scores.find { it.player.key == player.key && it.pending }
            if (model.sharing != Sharing.Local && pending != null) {
                Label(pending.pendingLabel, 16)
            }
            Label((if (model.board.joined) "Family rank" else "Device rank") + "    #${model.scores.rank(model.best)}")
        }
        Action("Play again") { model.playAgain() }
        if (model.personalId == null) Action(model.board.title, Cream) { model.leaderboard() }
        if (!boardMode) Action(if (model.board.joined || model.personalId != null) "Back" else "Main menu", Cream, onClick = model::back)
    }
}
