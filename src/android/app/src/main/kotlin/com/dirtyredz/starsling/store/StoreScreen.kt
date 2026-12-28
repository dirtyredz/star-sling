package com.dirtyredz.starsling.store

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.profiles.saveMessage
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.MenuAction
import com.dirtyredz.starsling.settings.MenuControl
import com.dirtyredz.starsling.settings.TitledMenu
import kotlinx.coroutines.delay

@Composable
internal fun StoreScreen(model: GameViewModel, exitToBoard: (() -> Unit)?, openSettings: () -> Unit) {
    val player = requireNotNull(model.player)
    val zoom = LocalZoom.current
    var category by rememberSaveable(player.key) { mutableStateOf(Category.Background) }
    var unlocked by remember(player.key) { mutableStateOf<Item?>(null) }
    LaunchedEffect(unlocked) {
        if (unlocked != null) {
            delay(1800)
            unlocked = null
        }
    }
    val board = exitToBoard != null
    BoxWithConstraints(Modifier.fillMaxSize().then(if (board) Modifier else Modifier.safeDrawingPadding())) {
        val previewHeight = ((maxHeight - (if (board) 358.dp else 320.dp)) / 2 -
            108.dp * zoom).coerceIn(84.dp * zoom, 175.dp * zoom)
        TitledMenu("Store", model::back, exitToBoard, wide = board, actions = {
            // Picture only: the name would squeeze the title, and the footer already shows it.
            Box(Modifier.size(if (board) 64.dp else 48.dp).background(Cream, CircleShape)
                .border(3.dp, Plum, CircleShape).semantics { contentDescription = player.display },
                contentAlignment = Alignment.Center) {
                PlayerPictureArt(model.picture(player), 36)
            }
            MenuControl("Settings", R.drawable.menu_gear, board, click = openSettings)
        }, footer = {
            MenuAction("Back to " + player.display, Cream, click = model::back)
            if (exitToBoard == null) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val saved = model.personal
                    Label(saved?.saveMessage() ?: "Unlocked items belong to " + player.display + ".", 15, lines = 3)
                }
            }
        }) {
            Categories(category) {
                category = it
                unlocked = null
            }
            StoreCatalog.items(category).chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (item in pair) {
                        ItemCard(item, model.inventory, unlocked == item, model.canPlay(player),
                            previewHeight, Modifier.weight(1f)) {
                            unlocked = if (model.equip(item)) item else null
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Categories(current: Category, change: (Category) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup().background(Cream, CircleShape)
        .border(3.dp, Plum, CircleShape).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
        for (category in Category.entries) {
            val active = category == current
            val weight = when (category) {
                Category.Background -> .39f
                Category.Launcher -> .33f
                Category.Balloons -> .28f
            }
            Box(Modifier.weight(weight).heightIn(min = 48.dp).clip(CircleShape)
                .then(if (active) Modifier.background(Gold).border(2.dp, Plum, CircleShape) else Modifier)
                .selectable(active, role = Role.Tab) { change(category) },
                contentAlignment = Alignment.Center) {
                Label(category.tab, 15, lines = 2)
            }
        }
    }
}

@Composable
private fun ItemCard(item: Item, inventory: Inventory, justUnlocked: Boolean, enabled: Boolean,
                     height: Dp, modifier: Modifier, use: () -> Unit) {
    val active = item in inventory.selected
    val owned = item.id in inventory.owned
    val action = when {
        active -> "✓  Selected"
        owned -> "Select"
        else -> "Unlock & use"
    }
    val status = when {
        justUnlocked -> "Just unlocked!"
        owned -> "Unlocked"
        else -> "Free"
    }
    val shape = RoundedCornerShape(21.dp)
    Column(modifier.background(Plum, shape).padding(bottom = 4.dp).clip(shape)
        .background(if (active) Gold else Cream).border(3.dp, Plum, shape)
        .semantics {
            selected = active
            stateDescription = if (owned) "Unlocked" else "Locked"
            if (justUnlocked) liveRegion = LiveRegionMode.Polite
        }
        .clickable(enabled = enabled, role = Role.Button, onClickLabel = action, onClick = use)
        .padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ItemPreview(item, Modifier.fillMaxWidth().height(height))
        Label(item.title, 18, title = true, lines = 2)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!owned) Canvas(Modifier.size(18.dp)) {
                val u = size.width / 18f
                drawArc(Plum, 180f, 180f, false, Offset(4 * u, u), Size(8 * u, 13 * u), style = Stroke(2 * u))
                drawRoundRect(Plum, Offset(u, 7 * u), Size(14 * u, 10 * u), CornerRadius(2 * u))
                drawCircle(Cream, 1.5f * u, Offset(8 * u, 12 * u))
            }
            Label(status, 15, lines = 2)
        }
        Box(Modifier.fillMaxWidth().heightIn(min = 42.dp * LocalZoom.current)
            .background(if (owned) Mint else Gold, CircleShape).border(2.dp, Plum, CircleShape),
            contentAlignment = Alignment.Center) {
            Label(action, 16, title = true, lines = 2)
        }
    }
}
