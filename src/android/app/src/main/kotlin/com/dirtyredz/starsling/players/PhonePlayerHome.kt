package com.dirtyredz.starsling.players

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.session.GameViewModel

@Composable
internal fun PhonePlayerHome(model: GameViewModel, primary: PlayerName, edit: (PlayerName) -> Unit) {
    Portrait(model, primary) { edit(primary) }
    PlayButton("Play as ${primary.display}") { model.selectPlayer(primary) }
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
private fun PlayButton(text: String, click: () -> Unit) {
    Button(click, Modifier.fillMaxWidth().heightIn(min = (56 * LocalZoom.current).dp),
        border = BorderStroke(3.dp, Plum), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
        Box(Modifier.clearAndSetSemantics { }) { Label("▶", 22) }
        Spacer(Modifier.width(8.dp))
        Label(text, 23, title = true, lines = 3)
    }
}

@Composable
internal fun PhoneLink(text: String, click: () -> Unit) {
    Box(Modifier.clickable(role = Role.Button, onClick = click)
        .sizeIn(minWidth = 72.dp, minHeight = 48.dp).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center) { Label(text, 16, lines = 2) }
}
