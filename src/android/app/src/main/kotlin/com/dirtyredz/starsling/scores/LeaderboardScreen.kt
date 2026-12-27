package com.dirtyredz.starsling.scores

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.play.*
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.*
import com.dirtyredz.starsling.sharing.*
import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.game.Difficulty

@Composable
fun LeaderboardScreen(model: GameViewModel, exitToBoard: (() -> Unit)?, openSettings: () -> Unit) {
    val rows = model.scores.standings()
    val current = model.player
    val board = exitToBoard != null
    val sharing = model.sharing
    val session = model.board
    TitledMenu("Scores", model::back, exitToBoard,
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
            val destination = when {
                !board -> "Main Menu"
                session.joined -> "Choose a player"
                else -> "Switch player"
            }
            MenuAction(destination, if (current == null && board) Gold else Cream, click = model::switchPlayer)
        }
    ) {
        if (session.configured) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (family in listOf(false, true)) Box(Modifier.weight(1f)) {
                    Action(if (family) "Family" else "Device", if (family == session.joined) Gold else Lilac,
                        enabled = !session.busy) {
                        if (family != session.joined) {
                            val state = session.state
                            if (family && (!state.online || state.provisional || state.membership.board == null)) model.boards()
                            else session.selectFamily(family, Screen.Scores)
                        }
                    }
                }
            }
            if (session.message.isNotEmpty()) Panel { Label(session.message, 16, lines = 4) }
        }
        if (session.joined) {
            Panel(Modifier.fillMaxWidth()) {
                Label("Everyone here can play any name. The score and picture are shared.", 16, lines = 4)
                Action("Manage board", Lilac) { model.boards() }
                RestoreNames(session)
            }
        }
        if (!board) {
            PhoneStandings(model, rows)
            return@TitledMenu
        }
        val unscored = session.unscored
        for (player in unscored) UnscoredPlayer(model, player) { NameControls(session, player) }
        if (rows.isEmpty()) {
            if (unscored.isEmpty()) Panel { Label("Play first to claim a star!", lines = Int.MAX_VALUE) }
        } else if (!session.configured) Row(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom) {
            val colors = listOf(Gold, Color(0xffd9daff), jewels[2])
            for (i in listOf(1, 0, 2)) {
                val row = rows.getOrNull(i) ?: continue
                Panel(Modifier.weight(1f), colors[i],
                    PaddingValues(horizontal = 4.dp, vertical = 14.dp), 6.dp) {
                    PlayerPictureArt(model.picture(row.player), if (i == 0) 68 else 44)
                    Rank(rows.rank(row.score))
                    Label(row.player.display, 16, lines = Int.MAX_VALUE)
                    Label(row.score.toString(), if (row.score >= 1000) 21 else 30, title = true, lines = Int.MAX_VALUE)
                    PlayerFlags(row, sharing, current?.key == row.player.key)
                }
            }
        }
        val listed = if (session.configured) rows else rows.drop(3)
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
                        if (session.joined) NameControls(session, row.player)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

internal fun stackScore(width: Float, zoom: Float, fontScale: Float): Boolean {
    val paddingAndGaps = 32 + 3 * 10 + 22
    val portrait = 40 * zoom
    val rankNameAndScore = (40 + 100 + 64) * zoom * fontScale
    return width < paddingAndGaps + portrait + rankNameAndScore
}

@Composable
private fun Rank(rank: Int) {
    Box(Modifier.background(Plum, CircleShape).padding(horizontal = 11.dp, vertical = 3.dp)) {
        Label("#$rank", 16, Cream, lines = Int.MAX_VALUE)
    }
}

@Composable
private fun PlayerFlags(row: Best, sharing: Sharing, current: Boolean) {
    if (row.pending && sharing != Sharing.Local) Label(row.pendingLabel, 13, lines = Int.MAX_VALUE)
    if (current) Box(Modifier.background(Cream, CircleShape).padding(horizontal = 12.dp, vertical = 2.dp)) {
        Label("YOU", 13, lines = Int.MAX_VALUE)
    }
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
