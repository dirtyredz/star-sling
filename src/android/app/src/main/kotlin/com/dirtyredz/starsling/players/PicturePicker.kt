package com.dirtyredz.starsling.players

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.PlayerPictureArt
import com.dirtyredz.starsling.session.GameViewModel

@Composable
fun PicturePicker(model: GameViewModel, player: PlayerName, editing: Boolean, boardMode: Boolean, cancel: () -> Unit) {
    var choice by rememberSaveable(player.key) { mutableStateOf<Int?>(null) }
    val selected = PlayerPicture.fromId(choice) ?: model.picture(player)
    val zoom = LocalZoom.current
    if (editing) {
        Label("${player.display}’s picture", 24, title = true, lines = 2)
        Label("Tap a picture to save it.", 16)
    } else {
        Label("Your first name", 16)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PlayerPictureArt(selected, 48)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Label(player.display, 22, title = true, lines = 2)
            }
            Box(Modifier.clickable(onClick = cancel).sizeIn(minWidth = 60.dp, minHeight = 48.dp),
                contentAlignment = Alignment.Center) { Label("Edit", 16) }
        }
        Label("Same first name? You share a score.", 14, lines = 2)
        if (!boardMode) Label("Pick your picture", 23, title = true)
    }
    val columns = if (boardMode) 4 else 3
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy((8 * zoom).dp)) {
        PlayerPicture.entries.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((7 * zoom).dp)) {
                row.forEach { picture ->
                    val active = picture == selected
                    val shape = RoundedCornerShape((17 * zoom).dp)
                    Box(Modifier.weight(1f).clip(shape)
                        .background(if (active) Color(0xffffe58a) else Color.White)
                        .border(((if (active) 3f else 1.6f) * zoom).dp,
                            if (active) Plum else Color(0xffdccde2), shape)
                        .selectable(active, role = Role.RadioButton) {
                            if (editing) model.choosePicture(player, picture, playNow = false)
                            else choice = picture.id
                        }) {
                        Column(Modifier.fillMaxWidth().padding(vertical = (7 * zoom).dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            PlayerPictureArt(picture, 68, describe = false)
                            Label(picture.name, 15)
                        }
                        if (active) Canvas(Modifier.align(Alignment.TopEnd).size((26 * zoom).dp)) {
                            val unit = size.width / 26
                            drawCircle(Color(0xff56e2cb), 11 * unit)
                            drawCircle(Plum, 11 * unit, style = Stroke(2 * unit))
                            val joint = center + Offset(-unit, 4 * unit)
                            drawLine(Plum, center - Offset(5 * unit, 0f), joint, 3 * unit, StrokeCap.Round)
                            drawLine(Plum, joint, center + Offset(6 * unit, -4 * unit), 3 * unit, StrokeCap.Round)
                        }
                    }
                }
            }
        }
    }
    if (editing) Action("Cancel", Cream, onClick = cancel)
    else Action("Let’s play") {
        if (choice == null) model.start(player)
        else model.choosePicture(player, selected, playNow = true)
    }
}
