package com.dirtyredz.starsling.store

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*

@Composable
internal fun ItemCard(item: Item, inventory: Inventory, justUnlocked: Boolean, enabled: Boolean,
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
