package com.dirtyredz.starsling.scores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.Difficulty
import com.dirtyredz.starsling.play.PlayerPictureArt
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.sharing.NameControls

internal data class PhoneStanding(
    val player: PlayerName,
    val best: Best?,
    val offersPlay: Boolean,
    val offersMenu: Boolean
)

internal fun phoneStandings(
    rows: List<Best>, unscored: List<PlayerName>, current: PlayerName?, configured: Boolean, joined: Boolean
): List<PhoneStanding> = buildList {
    for (player in unscored) add(PhoneStanding(player, null, offersPlay = true, offersMenu = true))
    for (row in rows) {
        add(PhoneStanding(row.player, row, configured || current?.key == row.player.key, configured && joined))
    }
    // The former footer also offered the current player before their first recorded turn.
    if (current != null && none { it.player.key == current.key }) {
        add(PhoneStanding(current, null, offersPlay = true, offersMenu = false))
    }
}

@Composable
internal fun PhoneStandings(model: GameViewModel, rows: List<Best>) {
    val session = model.board
    val current = model.player?.takeIf { session.names.visible(it.key) }
    val entries = phoneStandings(rows, session.unscored, current, session.configured, session.joined)
    if (entries.isEmpty()) {
        Panel { Label("Play first to claim a star!", lines = Int.MAX_VALUE) }
        return
    }
    var menu by remember(session.databaseScope) { mutableStateOf<String?>(null) }
    val waiting = rows.firstOrNull { it.pending && model.sharing != Sharing.Local }
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(8.dp), gap = 0.dp) {
        entries.forEachIndexed { index, entry ->
            val player = entry.player
            val best = entry.best
            val open = entry.offersMenu && menu == player.key
            val active = current?.key == player.key
            if (index > 0) HorizontalDivider(thickness = 2.dp, color = Plum.copy(alpha = .12f))
            Column(Modifier.background(if (open || active) Gold.copy(alpha = .32f) else Color.Transparent)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val play = if (entry.offersPlay) Modifier.clickable(
                        enabled = session.canPlay(player), onClickLabel = "Play as ${player.display}"
                    ) { model.selectPlayer(player) } else Modifier
                    Row(Modifier.weight(1f).heightIn(min = 60.dp).then(play).padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.background(Plum, CircleShape).padding(horizontal = 6.dp, vertical = 4.dp)) {
                                Label(if (best == null) "–" else "#${rows.rank(best.score)}", 14, Cream)
                            }
                            if (active) Label("YOU", 11)
                        }
                        PlayerPictureArt(model.picture(player), 34)
                        Box(Modifier.weight(1f)) { Label(player.display, 16) }
                        if (best != null) {
                            Label("Level ${Difficulty.highestStart(best.score)}", 13)
                            if (waiting != null && best.pending) Label("↑", 14)
                            Label(best.score.toString(), 20, title = true)
                        } else Label("No score yet", 13)
                    }
                    if (entry.offersMenu) {
                        val action = if (open) "Close menu" else "More options"
                        IconButton(onClick = { menu = if (open) null else player.key },
                            modifier = Modifier.size(48.dp).semantics { contentDescription = "$action for ${player.display}" }) {
                            Label(if (open) "×" else "⋯", 24)
                        }
                    }
                }
                if (open) Column(Modifier.padding(horizontal = 6.dp).padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    NameControls(session, player)
                }
            }
        }
        if (waiting != null) Label("↑ ${waiting.pendingLabel}", 14)
    }
    if (entries.any { it.offersPlay && session.canPlay(it.player) }) {
        Label(if (session.configured) "Tap a row to play as that player." else "Tap your row to play.",
            16, Cream, lines = 2)
    }
}
