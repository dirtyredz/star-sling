package com.dirtyredz.starsling.scores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.gameplay.play.jewels
import com.dirtyredz.starsling.session.GameViewModel

/** The players who stand above the list: device-only scores, or a joined Family on a phone. */
internal fun podium(rows: List<Best>, configured: Boolean, joinedPhone: Boolean) =
    if (!configured || joinedPhone) rows.take(3) else emptyList()

/** [top] stands second, first, third. On a phone each stand in [playable] opens that player. */
@Composable
internal fun Podium(
    model: GameViewModel, rows: List<Best>, top: List<Best>, phone: Boolean, playable: Set<String> = emptySet()
) {
    if (top.isEmpty()) return
    val current = model.player
    Row(Modifier.fillMaxWidth().padding(top = if (phone) 6.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(if (phone) 5.dp else 6.dp),
        verticalAlignment = Alignment.Bottom) {
        val colors = listOf(Gold, Color(0xffd9daff), jewels[2])
        for (i in listOf(1, 0, 2)) {
            val row = top.getOrNull(i) ?: continue
            val play = if (row.player.key in playable) Modifier.clickable(
                enabled = model.board.canPlay(row.player), onClickLabel = "Play as ${row.player.display}"
            ) { model.selectPlayer(row.player) } else Modifier
            Panel(Modifier.weight(1f).then(play), colors[i],
                PaddingValues(horizontal = 4.dp, vertical = if (phone) 20.dp else 14.dp), 6.dp) {
                PlayerPictureArt(model.picture(row.player), if (i == 0) 68 else 44)
                Rank(rows.rank(row.score))
                Label(row.player.display, 16, lines = Int.MAX_VALUE)
                Label(row.score.toString(), if (row.score >= 1000) 21 else 30, title = true, lines = Int.MAX_VALUE)
                PlayerFlags(row, model.sharing, current?.key == row.player.key)
            }
        }
    }
}

@Composable
internal fun Rank(rank: Int) {
    Box(Modifier.background(Plum, CircleShape).padding(horizontal = 11.dp, vertical = 3.dp)) {
        Label("#$rank", 16, Cream, lines = Int.MAX_VALUE)
    }
}

@Composable
internal fun PlayerFlags(row: Best, sharing: Sharing, current: Boolean) {
    if (row.pending && sharing != Sharing.Local) Label(row.pendingLabel, 13, lines = Int.MAX_VALUE)
    if (current) Box(Modifier.background(Cream, CircleShape).padding(horizontal = 12.dp, vertical = 2.dp)) {
        Label("YOU", 13, lines = Int.MAX_VALUE)
    }
}
