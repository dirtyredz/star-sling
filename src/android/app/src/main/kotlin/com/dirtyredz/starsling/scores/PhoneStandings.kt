package com.dirtyredz.starsling.scores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.game.Difficulty
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.session.GameViewModel

internal data class PhoneStanding(val player: PlayerName, val best: Best?, val offersPlay: Boolean)

internal data class PhoneScores(val podium: List<PhoneStanding>, val list: List<PhoneStanding>)

/** Also orders the wall board's Scores, which passes no current player: unscored names follow every ranked row. */
internal fun phoneStandings(
    rows: List<Best>, unscored: List<PlayerName>, current: PlayerName?, configured: Boolean, joined: Boolean
): PhoneScores {
    val ranked = rows.map { PhoneStanding(it.player, it, configured || current?.key == it.player.key) }
    val stands = podium(rows, configured, joined).size
    val list = buildList {
        addAll(ranked.drop(stands))
        for (player in unscored) add(PhoneStanding(player, null, offersPlay = true))
        // The former footer also offered the current player before their first recorded turn.
        if (current != null && (unscored + rows.map { it.player }).none { it.key == current.key }) {
            add(PhoneStanding(current, null, offersPlay = true))
        }
    }
    return PhoneScores(ranked.take(stands), list)
}

@Composable
internal fun PhoneStandings(model: GameViewModel, rows: List<Best>) {
    val session = model.board
    val current = model.player?.takeIf { session.names.visible(it.key) }
    val scores = phoneStandings(rows, session.unscored, current, session.configured, session.joined)
    val entries = scores.list
    if (scores.podium.isEmpty() && entries.isEmpty()) {
        Panel { Label("Play first to claim a star!", lines = Int.MAX_VALUE) }
        return
    }
    Podium(model, rows, scores.podium.mapNotNull { it.best }, phone = true,
        playable = scores.podium.filter { it.offersPlay }.map { it.player.key }.toSet())
    val waiting = entries.mapNotNull { it.best }.firstOrNull { it.pending && model.sharing != Sharing.Local }
    if (entries.isNotEmpty()) Panel(Modifier.fillMaxWidth(), padding = PaddingValues(8.dp), gap = 0.dp) {
        entries.forEachIndexed { index, entry ->
            val player = entry.player
            val best = entry.best
            val active = current?.key == player.key
            if (index > 0) HorizontalDivider(thickness = 2.dp, color = Plum.copy(alpha = .12f))
            val play = if (entry.offersPlay) Modifier.clickable(
                enabled = session.canPlay(player), onClickLabel = "Play as ${player.display}"
            ) { model.selectPlayer(player) } else Modifier
            Row(Modifier.fillMaxWidth().background(if (active) Gold.copy(alpha = .32f) else Color.Transparent)
                .heightIn(min = 60.dp).then(play).padding(horizontal = 4.dp),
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
        }
        if (waiting != null) Label("↑ ${waiting.pendingLabel}", 14)
    }
    if ((scores.podium + entries).any { it.offersPlay && session.canPlay(it.player) }) {
        Label(if (session.configured) "Tap a player to play as them." else "Tap your name to play.",
            16, Cream, lines = 2)
    }
}
