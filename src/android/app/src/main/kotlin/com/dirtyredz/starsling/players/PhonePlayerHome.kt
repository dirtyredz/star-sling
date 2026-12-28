package com.dirtyredz.starsling.players

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.sharing.Lilac

private val tileColors = listOf(Color(0xffffe5af), Color(0xffffdbeb), Color(0xffbdf8ee))

@Composable
internal fun PhonePlayerHome(
    model: GameViewModel, players: List<PlayerName>, primary: PlayerName,
    edit: (PlayerName) -> Unit, change: () -> Unit, add: () -> Unit
) {
    val prefs = model.board.phoneSettings
    var more by remember { mutableStateOf(prefs.showMore) }
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(more, role = Role.Switch, onValueChange = {
            prefs.showMore = it
            more = it
        }).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { Label("Show more players", 20, title = true, lines = 2) }
        Switch(checked = more, onCheckedChange = null, colors = SwitchDefaults.colors(
            checkedThumbColor = Plum, checkedBorderColor = Plum, checkedTrackColor = Gold,
            uncheckedThumbColor = Plum, uncheckedBorderColor = Plum, uncheckedTrackColor = Lilac
        ))
    }
    if (more) {
        Label("Who’s playing?", 25, title = true)
        Label("Tap your player for Store & Play", 16)
        players.chunked(3).forEach { RecentPlayers(it, model, phone = true, edit = edit) }
    } else {
        Portrait(model, primary) { edit(primary) }
        PhoneButton("Play as ${primary.display}", "▶", Gold) { model.selectPlayer(primary) }
    }
    PhoneLink("Change primary player", change)
    PhoneButton("Add a player", "+", Lilac, add)
}

@Composable
private fun Portrait(model: GameViewModel, player: PlayerName, edit: () -> Unit) {
    val zoom = LocalZoom.current
    Row(Modifier.fillMaxWidth().padding(vertical = (6 * zoom).dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        Label("✧", 32)
        Box(Modifier.size((140 * zoom).dp).clip(CircleShape).background(tileColors.first())
            .border(3.dp, Plum, CircleShape)
            .semantics { contentDescription = "Edit ${player.display}’s picture" }
            .clickable(role = Role.Button, onClick = edit), contentAlignment = Alignment.Center) {
            PlayerPictureArt(model.picture(player), 112, describe = false)
        }
        Label("✧", 32)
    }
}

@Composable
private fun PhoneButton(text: String, symbol: String, color: Color, click: () -> Unit) {
    Button(click, Modifier.fillMaxWidth().heightIn(min = (56 * LocalZoom.current).dp),
        border = BorderStroke(3.dp, Plum), colors = ButtonDefaults.buttonColors(containerColor = color)) {
        Box(Modifier.clearAndSetSemantics { }) { Label(symbol, 22) }
        Spacer(Modifier.width(8.dp))
        Label(text, if (color == Gold) 23 else 19, title = true, lines = 3)
    }
}

@Composable
internal fun PhoneLink(text: String, click: () -> Unit) {
    Box(Modifier.clickable(role = Role.Button, onClick = click)
        .sizeIn(minWidth = 72.dp, minHeight = 48.dp).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center) { Label(text, 16, lines = 2) }
}

@Composable
internal fun PrimaryChooser(
    model: GameViewModel, players: List<PlayerName>, primary: PlayerName,
    select: (PlayerName) -> Unit, cancel: () -> Unit
) {
    Label("Change primary player", 25, title = true, lines = 2)
    Label("Tap a name to make it the first\nplayer on this phone.", 16, lines = 3)
    players.forEachIndexed { index, player ->
        val shape = RoundedCornerShape((18 * LocalZoom.current).dp)
        val active = player.key == primary.key
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(shape)
            .background(tileColors[index % tileColors.size]).border(2.dp, Plum, shape)
            .semantics { selected = active }.clickable(role = Role.Button) { select(player) }
            .padding(10.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlayerPictureArt(model.picture(player), 46, describe = false)
            Box(Modifier.weight(1f)) { Label(player.display, 20, title = true, lines = 3) }
            Label(if (active) "✓ Primary" else "›", 15)
        }
    }
    PhoneLink("Cancel", cancel)
}

@Composable
internal fun RecentPlayers(recent: List<PlayerName>, model: GameViewModel, phone: Boolean = false, edit: (PlayerName) -> Unit) {
    val zoom = LocalZoom.current
    val shape = RoundedCornerShape((18 * zoom).dp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        recent.forEachIndexed { i, row ->
            Column(Modifier.weight(1f).clip(shape).background(tileColors[i]).border(2.dp, Plum, shape)) {
                Column(Modifier.fillMaxWidth().clickable { model.selectPlayer(row) }.padding(vertical = (8 * zoom).dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerPictureArt(model.picture(row), if (phone) 43 else 38)
                    Label(row.display, 18, title = true)
                }
                Spacer(Modifier.fillMaxWidth().height(2.dp).background(Plum))
                Box(Modifier.fillMaxWidth().height((48 * zoom).dp)
                    .semantics { contentDescription = "Edit ${row.display}’s picture" }
                    .clickable { edit(row) }, contentAlignment = Alignment.Center) {
                    Label("Edit", 16)
                }
            }
        }
        if (phone) repeat(3 - recent.size) { Spacer(Modifier.weight(1f)) }
    }
}
