package com.dirtyredz.starsling.scores

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.gameplay.play.*
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.*
import com.dirtyredz.starsling.sharing.*
import com.dirtyredz.starsling.gameplay.game.Difficulty

@Composable
fun LeaderboardScreen(model: GameViewModel, exitToBoard: (() -> Unit)?, openSettings: () -> Unit) {
    val rows = model.scores.standings()
    val current = model.player
    val board = exitToBoard != null
    val sharing = model.sharing
    val session = model.board
    TitledMenu("Scores", model::back, board,
        flushBottom = !board && session.joined,
        status = { SharingStatus(sharing, board) },
        actions = {
            if (sharing != Sharing.Local) {
                MenuControl("Refresh", R.drawable.menu_refresh, board,
                    enabled = sharing != Sharing.Refreshing, click = model::refresh)
            }
            MenuControl("Settings", R.drawable.menu_gear, board, click = openSettings)
        },
        footer = {
            if (board && current != null) MenuAction("Play as ${current.display}") { model.selectPlayer(current) }
            if (board && session.joined) MenuAction("Manage board", Lilac) { model.boards() }
            // Phones leave with Back.
            if (board) MenuAction(if (session.joined) "Choose a player" else "Switch player",
                if (current == null) Gold else Cream, click = model::switchPlayer)
        }
    ) {
        if (session.configured && session.message.isNotEmpty()) Panel { Label(session.message, 16, lines = 4) }
        if (session.joined) {
            Panel(Modifier.fillMaxWidth()) {
                Label("Everyone here can play any name. The score and picture are shared.", 16, lines = 4)
            }
        }
        if (!board) {
            PhoneStandings(model, rows)
            if (session.joined) MenuAction("Manage board", Lilac) { model.boards() }
            return@TitledMenu
        }
        val (top, listed) = wallStandings(rows, session.configured)
        val unscored = session.unscored
        if (rows.isEmpty() && unscored.isEmpty()) Panel { Label("Play first to claim a star!", lines = Int.MAX_VALUE) }
        Podium(model, rows, top, phone = false)
        if (listed.isNotEmpty()) BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = stackScore(maxWidth.value, LocalZoom.current, LocalDensity.current.fontScale)
            Panel(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 16.dp,
                vertical = 8.dp), gap = 0.dp) {
                listed.forEachIndexed { i, row ->
                    if (i > 0) HorizontalDivider(thickness = 2.dp, color = Plum.copy(alpha = .12f))
                    Row(Modifier.fillMaxWidth().heightIn(min = 65.dp)
                        .padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Rank(rows.rank(row.score))
                        PlayerPictureArt(model.picture(row.player), 40)
                        Column(Modifier.weight(1f)) {
                            Label(row.player.display, lines = Int.MAX_VALUE)
                            if (stacked) Label(row.score.toString(), 23, title = true, lines = Int.MAX_VALUE)
                            Label("Level " + Difficulty.highestStart(row.score), 15)
                            PlayerFlags(row, sharing, current?.key == row.player.key)
                        }
                        if (!stacked) Label(row.score.toString(), 23, title = true, lines = Int.MAX_VALUE)
                    }
                    if (session.configured) {
                        Action("Play as " + row.player.display, enabled = session.canPlay(row.player)) { model.selectPlayer(row.player) }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
        for (player in unscored) UnscoredPlayer(model, player)
    }
}

/** The wall board's podium and ranked list. Its footer offers the current player, so the list never adds one. */
internal fun wallStandings(rows: List<Best>, configured: Boolean): Pair<List<Best>, List<Best>> {
    val top = podium(rows, configured, joinedPhone = false)
    return top to rows.drop(top.size)
}

internal fun stackScore(width: Float, zoom: Float, fontScale: Float): Boolean {
    val paddingAndGaps = 32 + 3 * 10 + 22
    val portrait = 40 * zoom
    val rankNameAndScore = (40 + 100 + 64) * zoom * fontScale
    return width < paddingAndGaps + portrait + rankNameAndScore
}

@Composable
private fun SharingStatus(sharing: Sharing, board: Boolean) {
    val message = when (sharing) {
        Sharing.Local -> "Best runs on this device"
        Sharing.Cached -> "Offline · Showing saved scores"
        Sharing.Refreshing -> "Checking family scores…"
        Sharing.Shared -> "Family scores updated"
        Sharing.Full -> "Board full · Play an existing name"
        Sharing.Invalid -> "That name isn’t allowed."
        Sharing.Removed -> "A name is unavailable"
        Sharing.Rejected -> "Sharing denied · Showing saved scores"
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (sharing == Sharing.Shared) Image(painterResource(R.drawable.menu_check), null, Modifier.size(15.dp))
        val size = if (board) 17.sp else 14.sp
        Text(message, color = Cream, fontSize = size, lineHeight = size * 1.2f, fontWeight = FontWeight.Bold,
            style = TextStyle(shadow = Shadow(Plum, Offset(0f, 2f), 3f)))
    }
}
