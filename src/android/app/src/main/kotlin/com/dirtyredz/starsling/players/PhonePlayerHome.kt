package com.dirtyredz.starsling.players

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.accounts.rememberAccountEntry
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.profiles.saveMessage
import com.dirtyredz.starsling.settings.MenuAction
import com.dirtyredz.starsling.settings.SettingsRoute
import com.dirtyredz.starsling.session.GameViewModel

@Composable
internal fun PhonePlayerHome(model: GameViewModel, player: PlayerName) {
    val enabled = model.canPlay(player)
    Panel(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
            PlayerPictureArt(model.picture(player), 56, describe = false)
            Label(player.display, 24, title = true, lines = 2)
        }
    }
    HubButton(play = true, enabled = enabled, click = model::begin)
    if (model.highestStart > 1) MenuAction("Change level", Cream, enabled = enabled, click = model::changeLevel)
    HubButton(play = false, enabled = enabled, click = model::openStore)
    if (!model.board.joined && model.saves?.active != null &&
        rememberAccountEntry(model.board.state.online, boardMode = false)) {
        model.personal?.let { Panel { Label(it.saveMessage(), 16, lines = 3) } }
        MenuAction(if (model.personal == null) "Save this player" else "Account saves", Cream) {
            model.settings = SettingsRoute.Account
        }
    }
}

@Composable
internal fun PhoneLink(text: String, click: () -> Unit) {
    Box(Modifier.clickable(role = Role.Button, onClick = click)
        .sizeIn(minWidth = 72.dp, minHeight = 48.dp).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center) { Label(text, 16, lines = 2) }
}
