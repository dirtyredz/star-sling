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
        val scale = LocalDensity.current.fontScale
        val columns = storeColumns(board, scale)
        val rows = StoreCatalog.items(category).chunked(columns)
        val tabs = categoryRows(board, maxWidth, zoom, scale)
        val previewHeight = if (!board) 72.dp * zoom else
            ((maxHeight - 358.dp) / 2 - 108.dp * zoom).coerceIn(84.dp * zoom, 175.dp * zoom)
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
            val grid: @Composable () -> Unit = {
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (board) 12.dp else 8.dp)) {
                        for (item in row) {
                            ItemCard(item, inventory, unlocked == item, model.canPlay(player),
                                compact = !board, previewHeight, Modifier.weight(1f)) {
                                unlocked = null
                                model.equip(item) { unlocked = item }
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            // Phone rows sit closer together than the page's other blocks, so three fit.
            if (board) grid() else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { grid() }
        }
    }
}

/** Large text takes a column away from the phone grid rather than cutting words off. */
internal fun storeColumns(board: Boolean, fontScale: Float) = if (board || fontScale > 1.2f) 2 else 3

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
                     compact: Boolean, height: Dp, modifier: Modifier, use: () -> Unit) {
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
    // A compact card has one pill, so it says what the other card says in two lines.
    val pill = when {
        justUnlocked -> "Unlocked!"
        owned -> action
        else -> status
    }
    val shape = RoundedCornerShape(if (compact) 16.dp else 21.dp)
    Column(modifier.background(Plum, shape).padding(bottom = 4.dp).clip(shape)
        .background(if (active) Gold else Cream).border(3.dp, Plum, shape)
        .semantics {
            selected = active
            stateDescription = if (owned) "Unlocked" else "Locked"
            if (justUnlocked) liveRegion = LiveRegionMode.Polite
        }
        .clickable(enabled = enabled && inventory.canUse(item), role = Role.Button, onClickLabel = action, onClick = use)
        .padding(if (compact) 5.dp else 9.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp)) {
        ItemPreview(item, Modifier.fillMaxWidth().height(height))
        if (compact) {
            // Room for two lines of name keeps the cards in a row level.
            val twoLines = with(LocalDensity.current) { (32.5f * LocalZoom.current).sp.toDp() }
            Box(Modifier.heightIn(min = twoLines), contentAlignment = Alignment.Center) {
                Label(item.title, 14, title = true, lines = 2)
            }
            Row(Modifier.fillMaxWidth().heightIn(min = 30.dp * LocalZoom.current)
                .background(if (owned) Mint else Gold, CircleShape).border(2.dp, Plum, CircleShape),
                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                if (!owned) Lock(14.dp)
                Label(pill, 13, title = true, lines = 2)
            }
        } else {
            Label(item.title, 18, title = true, lines = 2)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!owned) Lock(18.dp)
                Label(status, 15, lines = 2)
            }
            Box(Modifier.fillMaxWidth().heightIn(min = 42.dp * LocalZoom.current)
                .background(if (owned) Mint else Gold, CircleShape).border(2.dp, Plum, CircleShape),
                contentAlignment = Alignment.Center) {
                Label(action, 16, title = true, lines = 2)
            }
        }
    }
}

@Composable
private fun Lock(width: Dp) {
    Canvas(Modifier.size(width)) {
        val u = size.width / 18f
        drawArc(Plum, 180f, 180f, false, Offset(4 * u, u), Size(8 * u, 13 * u), style = Stroke(2 * u))
        drawRoundRect(Plum, Offset(u, 7 * u), Size(14 * u, 10 * u), CornerRadius(2 * u))
        drawCircle(Cream, 1.5f * u, Offset(8 * u, 12 * u))
    }
}
