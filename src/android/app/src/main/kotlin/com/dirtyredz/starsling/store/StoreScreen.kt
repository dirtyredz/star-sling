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
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R
import com.dirtyredz.starsling.players.profiles.saveMessage
import com.dirtyredz.starsling.session.GameViewModel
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
        val rows = StoreCatalog.items(category).chunked(2)
        val scale = LocalDensity.current.fontScale
        val tabs = categoryRows(board, maxWidth, zoom, scale)
        val extra = if (tabs.size > 1) 48.dp else 0.dp
        // A grid with no more to scroll to shares the whole height between its rows.
        val fill = !board && rowsFill(rows.size, maxHeight - extra, zoom, scale, model.personal != null)
        val previewHeight = if (fill) null else ((maxHeight - (if (board) 358.dp else 320.dp + extra)) / 2 -
            108.dp * zoom).coerceIn(84.dp * zoom, 175.dp * zoom)
        val inventory = model.inventory
        TitledMenu("Store", model::back, board, wide = board, flushBottom = !board,
            page = if (board) null else category,
        actions = {
            MenuControl("Settings", R.drawable.menu_gear, board, click = openSettings)
        }, footer = {
            val saved = model.personal
            if (!board && saved != null) {
                Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
                    Label(saved.saveMessage(), 15, lines = 3)
                }
            }
        }) {
            Categories(tabs, category) {
                category = it
                unlocked = null
            }
            rows.forEach { pair ->
                Row(Modifier.fillMaxWidth().then(if (fill) Modifier.weight(1f) else Modifier),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (item in pair) {
                        ItemCard(item, inventory, unlocked == item, model.canPlay(player),
                            previewHeight, Modifier.weight(1f).then(if (fill) Modifier.fillMaxHeight() else Modifier)) {
                            unlocked = null
                            model.equip(item) { unlocked = item }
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
    val chrome = 170.dp + if (saved) 40.dp * zoom else 0.dp
    return rows <= 2 && maxHeight >= chrome + (115.dp + 84.dp) * zoom * fontScale.coerceAtLeast(1f) * 2
}

internal fun categoryRows(board: Boolean, width: Dp, zoom: Float, fontScale: Float): List<List<Category>> {
    if (board) return listOf(StoreCatalog.gearCategories)
    // Allow for the menu margins and the inset around the segmented control.
    val available = minOf(width, 420.dp * zoom) - 40.dp
    return Category.entries.chunked(if (available < 320.dp * zoom * fontScale) 2 else 4)
}

@Composable
private fun Categories(rows: List<List<Category>>, current: Category, change: (Category) -> Unit) {
    val shape = if (rows.size == 1) CircleShape else RoundedCornerShape(28.dp)
    Column(Modifier.fillMaxWidth().selectableGroup().background(Cream, shape)
        .border(3.dp, Plum, shape).padding(4.dp)) {
        for (row in rows) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                for (category in row) {
                    val active = category == current
                    val weight = if (row.size == 2) 1f else when (category) {
                        Category.Background -> .39f
                        Category.Launcher -> .33f
                        Category.Balloons, Category.Picture -> .28f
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
    }
}

@Composable
private fun ItemCard(item: Item, inventory: Inventory, justUnlocked: Boolean, enabled: Boolean,
                     height: Dp?, modifier: Modifier, use: () -> Unit) {
    val active = inventory.isSelected(item)
    val owned = item.id in inventory.owned
    val action = when {
        active -> "✓  Selected"
        owned -> "Select"
        item.price == 0 -> "Unlock & use"
        else -> "Unavailable"
    }
    val status = when {
        justUnlocked -> "Just unlocked!"
        owned -> "Unlocked"
        item.price == 0 -> "Free"
        else -> "Locked"
    }
    val shape = RoundedCornerShape(21.dp)
    Column(modifier.background(Plum, shape).padding(bottom = 4.dp).clip(shape)
        .background(if (active) Gold else Cream).border(3.dp, Plum, shape)
        .semantics {
            selected = active
            stateDescription = if (owned) "Unlocked" else "Locked"
            if (justUnlocked) liveRegion = LiveRegionMode.Polite
        }
        .clickable(enabled = enabled && inventory.canUse(item), role = Role.Button, onClickLabel = action, onClick = use)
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
