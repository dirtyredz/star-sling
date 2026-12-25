package com.dirtyredz.starsling.scores

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.*
import com.dirtyredz.starsling.session.GameViewModel

@Composable
fun LeaderboardScreen(model: GameViewModel) {
    val rows = model.scores.standings()
    val current = model.player
    Menu {
        Label("Family scores", 32, Cream, true)
        Label(when (model.sharing) {
            Sharing.Local -> "Best runs on this device"
            Sharing.Cached -> "Offline · Showing saved scores"
            Sharing.Refreshing -> "Checking family scores…"
            Sharing.Shared -> "Family scores updated"
            Sharing.Rejected -> "Sharing denied · Showing saved scores"
        }, 16, Cream, lines = 2)
        if (model.sharing != Sharing.Local) {
            Action("Refresh", Cream, model.sharing != Sharing.Refreshing) { model.refresh() }
        }
        if (rows.isEmpty()) Panel { Label("Play first to claim a star!", lines = 2) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            for (i in listOf(1, 0, 2)) {
                val row = rows.getOrNull(i) ?: continue
                Panel(Modifier.weight(1f), listOf(Gold, androidx.compose.ui.graphics.Color(0xffd9daff), jewels[2])[i]) {
                    PlayerPictureArt(model.picture(row.player), if (i == 0) 68 else 44)
                    Label("#${rows.rank(row.score)}")
                    Label(row.player.display, 16, lines = 2)
                    Label(row.score.toString(), if (row.score >= 1000) 21 else 30, title = true)
                    if (row.pending && model.sharing != Sharing.Local) Label(row.pendingLabel, 13, lines = 3)
                    if (current?.key == row.player.key) Label("YOU", 13)
                }
            }
        }
        if (rows.size > 3) Panel(Modifier.fillMaxWidth()) {
            rows.drop(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Label("#${rows.rank(row.score)}")
                    PlayerPictureArt(model.picture(row.player), 40)
                    Column(Modifier.weight(1f)) {
                        Label(row.player.display)
                        if (row.pending && model.sharing != Sharing.Local) Label(row.pendingLabel, 13, lines = 2)
                    }
                    if (current?.key == row.player.key) Label("YOU", 13)
                    Label(row.score.toString(), 23, title = true)
                }
            }
        }
        if (current != null) Action("Play as ${current.display}") { model.start(current) }
        Action("Switch player", Cream) { model.switchPlayer() }
        Action("Back", Cream) { model.back() }
    }
}
