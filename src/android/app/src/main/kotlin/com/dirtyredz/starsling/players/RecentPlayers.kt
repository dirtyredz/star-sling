package com.dirtyredz.starsling.players

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

internal val tileColors = listOf(Color(0xffffe5af), Color(0xffffdbeb), Color(0xffbdf8ee))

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
