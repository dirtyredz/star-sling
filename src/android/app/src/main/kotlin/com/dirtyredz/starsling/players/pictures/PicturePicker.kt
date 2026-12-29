package com.dirtyredz.starsling.players.pictures

import com.dirtyredz.starsling.store.StoreCatalog
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.PhoneLink
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.session.GameViewModel

@Composable
internal fun EditPlayerPicture(model: GameViewModel, player: PlayerName, close: () -> Unit) {
    EditPicture(model, player, cancel = close) { picture ->
        close()
        val id = model.personalId
        if (id == null) model.choosePicture(player, picture, playNow = true)
        else model.saves?.edit(id) { it.equip(StoreCatalog.picture(picture)) }
    }
}

@Composable
fun EditPicture(model: GameViewModel, player: PlayerName, cancel: () -> Unit, choose: (PlayerPicture) -> Unit) {
    val selected = model.picture(player)
    val zoom = LocalZoom.current
    val shape = RoundedCornerShape((32 * zoom).dp)
    Box(Modifier.widthIn(max = (382 * zoom).dp).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.padding(top = (48 * zoom).dp).background(Plum, shape)
            .padding(bottom = (7 * zoom).dp)) {
            Column(Modifier.fillMaxWidth().background(Color(0xfffff9ec), shape)
                .border((4 * zoom).dp, Plum, shape).padding(horizontal = (30 * zoom).dp)
                .padding(top = (66 * zoom).dp, bottom = (10 * zoom).dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Label("${player.display}’s picture", 32, title = true, lines = 3)
                Spacer(Modifier.height((7 * zoom).dp))
                Label("Tap a picture to save it.", 17, lines = 2)
                Spacer(Modifier.height((16 * zoom).dp))
                PictureGrid(selected, choose = choose)
                Spacer(Modifier.height((6 * zoom).dp))
                Box(Modifier.clickable(onClick = cancel).sizeIn(minWidth = 80.dp, minHeight = (48 * zoom).dp),
                    contentAlignment = Alignment.Center) {
                    Label("Cancel", 18, Color(0xff633ab6))
                }
            }
        }
        Box(Modifier.size((106 * zoom).dp).background(Color(0xffffcf45), CircleShape)
            .border((4 * zoom).dp, Plum, CircleShape), contentAlignment = Alignment.Center) {
            PlayerPictureArt(selected, 92, describe = false)
        }
    }
}

@Composable
fun PicturePicker(model: GameViewModel, player: PlayerName, boardMode: Boolean, edit: () -> Unit, cancel: () -> Unit) {
    var choice by rememberSaveable(player.key) { mutableStateOf<Int?>(null) }
    val selected = PlayerPicture.fromId(choice) ?: model.picture(player)
    if (boardMode) Label(if (model.board.joined) "Your nickname" else "Your first name", 16)
    val shape = RoundedCornerShape((18 * LocalZoom.current).dp)
    val summary = if (boardMode) Modifier else Modifier.background(Color(0xffffe5af), shape)
        .border(2.dp, Plum, shape).padding(8.dp)
    Row(Modifier.fillMaxWidth().then(summary), verticalAlignment = Alignment.CenterVertically) {
        PlayerPictureArt(selected, 48)
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Label(player.display, 22, title = true, lines = 2)
        }
        Box(Modifier.clickable(onClick = edit).sizeIn(minWidth = 60.dp, minHeight = 48.dp),
            contentAlignment = Alignment.Center) { Label("Edit", 16) }
    }
    Label(if (model.board.joined) "Everyone here shares this score and picture." else "Same first name? You share a score.", 14, lines = 3)
    val play = {
        if (choice == null) model.selectPlayer(player)
        else model.choosePicture(player, selected, playNow = true)
    }
    if (boardMode) {
        PictureGrid(selected) { choice = it.id }
        Action("Let’s play", onClick = play)
    } else {
        Label("Pick your picture", 23, title = true)
        PagedPictures(selected) { choice = it.id }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { PhoneLink("Cancel", cancel) }
            Box(Modifier.weight(2f)) { Action("Let’s play", onClick = play) }
        }
    }
}

private val phonePages = run {
    val first = listOf(PlayerPicture.Arcade, PlayerPicture.Storm, PlayerPicture.Prism,
        PlayerPicture.Rocket, PlayerPicture.Orbit, PlayerPicture.Shark)
    (first + (PlayerPicture.entries - first.toSet())).chunked(6)
}

@Composable
internal fun PagedPictures(selected: PlayerPicture?, choose: (PlayerPicture) -> Unit) {
    var page by rememberSaveable {
        mutableIntStateOf(phonePages.indexOfFirst { selected != null && selected in it }.coerceAtLeast(0))
    }
    PictureGrid(selected, phonePages[page], phone = true, choose = choose)
    PhoneLink("More pictures ›") { page = (page + 1) % phonePages.size }
}

@Composable
internal fun PictureGrid(selected: PlayerPicture?, pictures: List<PlayerPicture> = PlayerPicture.entries,
                         phone: Boolean = false,
                         choose: (PlayerPicture) -> Unit) {
    val zoom = LocalZoom.current
    val shape = RoundedCornerShape((20 * zoom).dp)
    Column(Modifier.widthIn(max = (322 * zoom).dp).fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(((if (phone) 8 else 13) * zoom).dp)) {
        pictures.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * zoom).dp)) {
                row.forEach { picture ->
                    val active = picture == selected
                    Box(Modifier.weight(1f).heightIn(min = 48.dp).aspectRatio(if (phone) 1.56f else 98f / 78f)
                        .background(if (active) Color(0xffffdf74) else Color(0xffefe9ff), shape)
                        .border(((if (active) 3f else 1.5f) * zoom).dp,
                            if (active) Plum else Color(0xffded4f7), shape)
                        .semantics { contentDescription = picture.name }
                        .selectable(active, role = Role.RadioButton) { choose(picture) },
                        contentAlignment = Alignment.Center) {
                        Box(Modifier.fillMaxHeight(72f / 78f).aspectRatio(1f)) {
                            PlayerPictureArt(picture, 72, describe = false)
                        }
                        if (active) Canvas(Modifier.align(Alignment.TopEnd)
                            .offset((6 * zoom).dp, (-5 * zoom).dp).size((30 * zoom).dp)) {
                            val unit = size.width / 30
                            drawCircle(Color(0xff28e1c8), 13 * unit)
                            drawCircle(Plum, 13 * unit, style = Stroke(3 * unit))
                            val joint = center + Offset(-unit, 5 * unit)
                            drawLine(Plum, center - Offset(6 * unit, 0f), joint, 3.5f * unit, StrokeCap.Round)
                            drawLine(Plum, joint, center + Offset(6 * unit, -4 * unit), 3.5f * unit, StrokeCap.Round)
                        }
                    }
                }
            }
        }
    }
}
