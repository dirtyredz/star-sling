package com.dirtyredz.starsling.players

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.session.GameViewModel

private const val columns = 3

@Composable
fun LevelScreen(model: GameViewModel, boardMode: Boolean) {
    val player = requireNotNull(model.player)
    Menu {
        Label("Choose a level", 36, Gold, true)
        Panel(Modifier.fillMaxWidth()) {
            Label(player.display, 24, title = true, lines = 2)
            (1..model.highestStart).chunked(columns).forEach { levels ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    levels.forEach { level ->
                        Box(Modifier.weight(1f)) { Action("$level") { model.chooseLevel(level) } }
                    }
                    repeat(columns - levels.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (!boardMode) Action("Back to " + player.display, Cream, onClick = model::back)
    }
}
