package com.dirtyredz.starsling.players

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.play.PlayerPictureArt
import com.dirtyredz.starsling.scores.standings
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.sharing.Lilac

internal enum class BoardRowSize(val height: Int, val gap: Int, val picture: Int, val nameSize: Int, val statsSize: Int) {
    Large(108, 14, 82, 27, 18),
    Compact(64, 6, 52, 23, 16);

    companion object {
        fun forPlayers(count: Int) = if (count <= 4) Large else Compact
    }
}

@Composable
internal fun BoardPlayerList(model: GameViewModel, add: () -> Unit, edit: (PlayerName) -> Unit) {
    val board = model.board
    val unscored = board.unscored
    val standings = model.scores.standings()
    val size = BoardRowSize.forPlayers(unscored.size + standings.size)
    BoxWithConstraints(Modifier.widthIn(max = 1080.dp).fillMaxSize()) {
        val zoom = (maxWidth.value / 540f).coerceIn(.7f, 2f)
        CompositionLocalProvider(LocalZoom provides zoom) {
            Column(Modifier.fillMaxSize().padding(horizontal = (16 * zoom).dp)
                .padding(top = (10 * zoom).dp, bottom = (16 * zoom).dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Label("Who’s playing?", 36, Gold, title = true)
                Label("Tap your row for Store & Play", 17, Color.White)
                LazyColumn(Modifier.weight(1f).padding(vertical = (8 * zoom).dp),
                    verticalArrangement = Arrangement.spacedBy((size.gap * zoom).dp, Alignment.CenterVertically)) {
                    items(unscored) { player -> PlayerRow(model, player, null, size, edit) }
                    items(standings) { row -> PlayerRow(model, row.player, row.score, size, edit) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((6 * zoom).dp)) {
                    FooterButton(if (board.state.pickedNamesOnly) "Pick a picture name" else "+ Add a nickname",
                        Cream, Modifier.weight(1.17f), add)
                    FooterButton("Family scores", Cream, Modifier.weight(1f)) { model.leaderboard() }
                    FooterButton("Manage board", Lilac, Modifier.weight(1f)) { model.boards() }
                }
            }
        }
    }
}

@Composable
private fun FooterButton(text: String, color: Color, modifier: Modifier, click: () -> Unit) {
    val zoom = LocalZoom.current
    Box(modifier.heightIn(min = maxOf(48.dp, (56 * zoom).dp)).clip(CircleShape)
        .background(color).border((2 * zoom).dp, Plum, CircleShape)
        .clickable(role = Role.Button, onClick = click).padding(4.dp), contentAlignment = Alignment.Center) {
        Label(text, 17, title = true, lines = 2)
    }
}

@Composable
private fun PlayerRow(model: GameViewModel, player: PlayerName, score: Int?, size: BoardRowSize,
                      edit: (PlayerName) -> Unit) {
    val zoom = LocalZoom.current
    val shape = RoundedCornerShape((21 * zoom).dp)
    val border = (2 * zoom).dp
    val playable = model.board.canPlay(player)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).shadow((2 * zoom).dp, shape)
        .clip(shape).background(Cream).border(border, Plum, shape)) {
        Row(Modifier.weight(1f).heightIn(min = maxOf(48.dp, (size.height * zoom).dp))
            .clickable(enabled = playable, role = Role.Button, onClickLabel = "Open player ${player.display}") {
                model.selectPlayer(player)
            }.padding(horizontal = (10 * zoom).dp),
            horizontalArrangement = Arrangement.spacedBy((12 * zoom).dp),
            verticalAlignment = Alignment.CenterVertically) {
            PlayerPictureArt(model.picture(player), size.picture)
            Column(Modifier.weight(1f)) {
                Label(player.display, size.nameSize, title = true)
                if (score != null) {
                    Label("Level ${Difficulty.highestStart(score)} · Best $score", size.statsSize, Color(0xff544470))
                }
            }
            Box(Modifier.width((90 * zoom).dp).heightIn(min = (42 * zoom).dp)
                .background(if (playable) Gold else Lilac, CircleShape).border(border, Plum, CircleShape),
                contentAlignment = Alignment.Center) {
                Label("Open ›", 18, title = true)
            }
        }
        if (score != null) {
            val enabled = !model.board.busy
            Box(Modifier.width(maxOf(48.dp, (58 * zoom).dp)).fillMaxHeight().background(Lilac)
                .semantics { contentDescription = "Edit picture for ${player.display}" }
                .clickable(enabled = enabled, role = Role.Button) { edit(player) }) {
                Spacer(Modifier.width(border).fillMaxHeight().background(Plum))
                Pencil(Modifier.align(Alignment.Center).size((23 * zoom).dp), enabled)
            }
        }
    }
}

@Composable
private fun Pencil(modifier: Modifier, enabled: Boolean) {
    val pencil = remember {
        Path().apply {
            moveTo(3f, 21f)
            lineTo(4f, 16f)
            lineTo(17f, 3f)
            quadraticTo(18f, 2f, 19f, 3f)
            lineTo(21f, 5f)
            quadraticTo(22f, 6f, 21f, 7f)
            lineTo(8f, 20f)
            close()
            moveTo(14f, 6f)
            lineTo(18f, 10f)
            moveTo(4f, 16f)
            lineTo(8f, 20f)
        }
    }
    Canvas(modifier) {
        scale(size.minDimension / 24f, pivot = Offset.Zero) {
            drawPath(pencil, Plum, alpha = if (enabled) 1f else .4f, style = Stroke(2f, join = StrokeJoin.Round))
        }
    }
}
