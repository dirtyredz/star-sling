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
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.session.GameViewModel

internal fun podium(rows: List<Best>) = rows.take(3)

internal fun podium(rows: List<Best>, configured: Boolean, joinedPhone: Boolean) =
    if (!configured || joinedPhone) podium(rows) else emptyList()

/** [Picker] is the board's player chooser: larger stands and portraits, and no score flags. */
internal enum class PodiumStyle { Standings, Picker }

/** [top] stands second, first, third. Each stand in [playable] opens that player. */
@Composable
internal fun Podium(
    model: GameViewModel, rows: List<Best>, top: List<Best>, phone: Boolean, playable: Set<String> = emptySet(),
    style: PodiumStyle = PodiumStyle.Standings, pictureAction: (@Composable (PlayerName) -> Unit)? = null
) {
    if (top.isEmpty()) return
    val current = if (phone) model.scoresPlayer else model.player
    PodiumRow(rows, top, phone, current, model.sharing, model::picture, play = { player ->
        if (player.key in playable) Modifier.clickable(
            enabled = model.board.canPlay(player), onClickLabel = "Play as ${player.display}"
        ) { model.selectPlayer(player) } else Modifier
    }, style = style, pictureAction = pictureAction)
}

@Composable
internal fun PodiumRow(
    rows: List<Best>, top: List<Best>, phone: Boolean, current: PlayerName?, sharing: Sharing,
    picture: (PlayerName) -> PlayerPicture, play: (PlayerName) -> Modifier,
    style: PodiumStyle = PodiumStyle.Standings, pictureAction: (@Composable (PlayerName) -> Unit)? = null
) {
    val picker = style == PodiumStyle.Picker
    val zoom = LocalZoom.current
    val gap = if (picker) (10 * zoom).dp else if (phone) 5.dp else 6.dp
    val padding = if (picker) (9 * zoom).dp else if (phone) 20.dp else 14.dp
    val step = ((if (picker) 48 else 40) * zoom).dp
    // Measure content plus its rank offset, then fill the remaining height to a common baseline.
    Row(Modifier.fillMaxWidth().padding(top = if (phone) 6.dp else 0.dp).height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(gap)) {
        val colors = listOf(Gold, Color(0xffd9daff), jewels[2])
        for (i in listOf(1, 0, 2)) {
            val row = top.getOrNull(i) ?: continue
            val rank = rows.rank(row.score)
            Panel(Modifier.weight(1f).padding(top = step * (rank - 1)).fillMaxHeight()
                .then(play(row.player)), colors[i],
                PaddingValues(horizontal = 4.dp, vertical = padding), if (picker) (5 * zoom).dp else 6.dp) {
                val diameter = if (picker) {
                    if (i == 0) 106 else 72
                } else if (i == 0) 68 else 44
                PlayerPictureArt(picture(row.player), diameter)
                if (pictureAction == null) Rank(rank) else {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((6 * zoom).dp)) {
                        Rank(rank)
                        pictureAction(row.player)
                    }
                }
                Label(row.player.display, if (picker) 20 else 16, lines = Int.MAX_VALUE)
                Label(row.score.toString(), if (row.score >= 1000) 21 else 30, title = true, lines = Int.MAX_VALUE)
                if (!picker) PlayerFlags(row, sharing, current?.key == row.player.key)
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
