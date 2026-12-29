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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.pictures.EditPlayerPicture
import com.dirtyredz.starsling.players.profiles.saveMessage
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.settings.MenuControl
import com.dirtyredz.starsling.settings.TitledMenu
import kotlinx.coroutines.delay

private val pictureRowHeight = 56.dp
private val pictureSpace = pictureRowHeight + 16.dp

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
        val rows = StoreCatalog.items(category).chunked(2)
        // A grid with no more to scroll to shares the whole height between its rows.
        val fill = !board && rowsFill(rows.size, maxHeight, zoom, LocalDensity.current.fontScale, model.personal != null)
        val previewHeight = if (fill) null else ((maxHeight - (if (board) 358.dp else 320.dp + pictureSpace)) / 2 -
            108.dp * zoom).coerceIn(84.dp * zoom, 175.dp * zoom)
        TitledMenu("Store", model::back, board, wide = board, flushBottom = !board, actions = {
            MenuControl("Settings", R.drawable.menu_gear, board, click = openSettings)
        }, footer = {
            val saved = model.personal
            if (!board && saved != null) {
                Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                    Label(saved.saveMessage(), 15, lines = 3)
                }
            }
        }) {
            if (!board) {
                var editing by rememberSaveable(player.key, model.personalId) { mutableStateOf(false) }
                val shape = RoundedCornerShape(21.dp)
                Row(Modifier.fillMaxWidth().heightIn(min = pictureRowHeight).clip(shape)
                    .background(Cream).border(3.dp, Plum, shape)
                    .clickable(enabled = model.canPlay(player), role = Role.Button,
                        onClickLabel = "Change picture") { editing = true }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    PlayerPictureArt(model.picture(player), 44)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Label("Player picture", 18, title = true, lines = 2)
                    }
                    Label("Free", 15)
                }
                if (editing) {
                    Dialog(onDismissRequest = { editing = false },
                        properties = DialogProperties(usePlatformDefaultWidth = false)) {
                        Menu { EditPlayerPicture(model, player) { editing = false } }
                    }
                }
            }
            Categories(category) {
                category = it
                unlocked = null
            }
            rows.forEach { pair ->
                Row(Modifier.fillMaxWidth().then(if (fill) Modifier.weight(1f) else Modifier),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (item in pair) {
                        ItemCard(item, model.inventory, unlocked == item, model.canPlay(player),
                            previewHeight, Modifier.weight(1f).then(if (fill) Modifier.fillMaxHeight() else Modifier)) {
                            unlocked = if (model.equip(item)) item else null
                        }
                    }
                }
            }
        }
    }
}

/** Whether a phone grid of at most two rows fits the window, so its cards can stretch to the bottom. */
internal fun rowsFill(rows: Int, maxHeight: Dp, zoom: Float, fontScale: Float, saved: Boolean): Boolean {
    // Header, tabs, gaps and the saved status; then each row's labels and smallest preview.
    val chrome = 170.dp + pictureSpace + if (saved) 40.dp * zoom else 0.dp
    return rows <= 2 && maxHeight >= chrome + (115.dp + 84.dp) * zoom * fontScale.coerceAtLeast(1f) * 2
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
                     height: Dp?, modifier: Modifier, use: () -> Unit) {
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
        ItemPreview(item, Modifier.fillMaxWidth()
            .then(if (height == null) Modifier.weight(1f) else Modifier.height(height)))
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
