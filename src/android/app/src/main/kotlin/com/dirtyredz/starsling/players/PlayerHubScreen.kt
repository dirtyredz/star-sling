package com.dirtyredz.starsling.players

import com.dirtyredz.starsling.players.profiles.saveMessage
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.accounts.rememberAccountEntry
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.gameplay.play.star
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.MenuAction
import com.dirtyredz.starsling.settings.MenuControl
import com.dirtyredz.starsling.settings.TitledMenu
import com.dirtyredz.starsling.store.*

@Composable
internal fun PlayerHubScreen(model: GameViewModel, exitToBoard: (() -> Unit)?, openSettings: () -> Unit) {
    val boardMode = exitToBoard != null
    val player = requireNotNull(model.player)
    val zoom = LocalZoom.current
    val enabled = model.canPlay(player)
    BoxWithConstraints(Modifier.safeDrawingPadding()) {
        // Short phones shrink the gear cards so every button shows without scrolling.
        val compact = !boardMode && maxHeight < (810 * zoom).dp
        val spacing = ((if (compact) 6 else 9) * zoom).dp
        TitledMenu(null, model::back, exitToBoard, wide = boardMode,
            actions = { MenuControl("Settings", R.drawable.menu_gear, boardMode, click = openSettings) }) {
            Panel(Modifier.fillMaxWidth(), gap = spacing) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayerPictureArt(model.picture(player), 56)
                    Label(player.display, 30, title = true, lines = 3)
                }
                for (item in model.inventory.selected) {
                    val shape = RoundedCornerShape(17.dp)
                    Row(Modifier.fillMaxWidth().background(Color(0xffffebbb), shape)
                        .border(2.dp, Plum, shape).padding(spacing),
                        verticalAlignment = Alignment.CenterVertically) {
                        ItemPreview(item,
                            Modifier.fillMaxWidth(if (compact) .26f else .34f).aspectRatio(112f / 76f))
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Label("✓  " + item.category.label, 14, lines = 2)
                            Label(item.title, 20, title = true, lines = 2)
                        }
                    }
                }
            }
            HubButton(play = true, enabled = enabled, click = model::begin)
            if (model.highestStart > 1) MenuAction("Change level", Cream, enabled = enabled, click = model::changeLevel)
            HubButton(play = false, enabled = enabled, click = model::openStore)
            if (!model.board.joined && model.saves?.active != null &&
                rememberAccountEntry(model.board.state.online, boardMode)) {
                model.personal?.let { Panel { Label(it.saveMessage(), 16, lines = 3) } }
                MenuAction(if (model.personal == null) "Save this player" else "Account saves", Cream) {
                    model.settings = com.dirtyredz.starsling.settings.SettingsRoute.Account
                }
            }
        }
    }
}

@Composable
private fun HubButton(play: Boolean, enabled: Boolean, click: () -> Unit) {
    val zoom = LocalZoom.current
    Button(click, Modifier.fillMaxWidth().heightIn(min = ((if (play) 72 else 54) * zoom).dp),
        enabled = enabled, border = BorderStroke(3.dp, Plum), elevation = ButtonDefaults.buttonElevation(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (play) Gold else Mint)) {
        Canvas(Modifier.size((26 * zoom).dp)) {
            val u = size.width / 26f
            if (play) {
                drawPath(Path().apply {
                    moveTo(5 * u, 0f)
                    lineTo(25 * u, 13 * u)
                    lineTo(5 * u, 26 * u)
                    close()
                }, Plum)
            } else {
                drawArc(Plum, 180f, 180f, false, Offset(7 * u, u), Size(12 * u, 14 * u), style = Stroke(3 * u))
                drawRoundRect(Plum, Offset(0f, 6 * u), Size(26 * u, 20 * u), CornerRadius(4 * u))
                drawRoundRect(Cream, Offset(2 * u, 8 * u), Size(22 * u, 16 * u), CornerRadius(2 * u))
                star(Offset(13 * u, 16 * u), 7 * u, Gold)
            }
        }
        Spacer(Modifier.width(10.dp))
        Label(if (play) "Play" else "Open Store", if (play) 34 else 21, title = true, lines = 2)
    }
}
