package com.dirtyredz.starsling.results

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.Stage
import com.dirtyredz.starsling.play.*
import com.dirtyredz.starsling.scores.rank
import com.dirtyredz.starsling.session.GameViewModel

@Composable
fun ResultScreen(model: GameViewModel) {
    val player = requireNotNull(model.player)
    val won = model.run.stage == Stage.Won
    Menu {
        Animal(player.key, 88)
        Label(if (won) "★ All 30! ★" else "So close!", 36, Gold, true)
        Panel(Modifier.fillMaxWidth()) {
            Label("${player.display}’s score", 24, title = true, lines = 2)
            Label("★ ${model.run.score} ★", 52, jewels[0], true)
            if (won) Label("Every balloon popped!")
            else Label("Missed balloon ${model.run.score + 1} of 30", 16)
            if (model.improved) Label("★ New personal best! ★", 21, jewels[0], true)
            Label("Your best    ${model.best}")
            Label("Family rank    #${model.scores.rank(model.best)}")
        }
        Action("Play again") { model.start(player) }
        Action("Family scores", Cream) { model.leaderboard() }
        Action("Switch player", Cream) { model.switchPlayer() }
    }
}
