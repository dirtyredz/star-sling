package com.dirtyredz.starsling.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R

@Composable
fun TitledMenu(
    title: String?, back: () -> Unit, board: Boolean,
    status: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
    wide: Boolean = false,
    page: Any? = null,
    // The scrolling content reaches the bottom inset, with no page margin under it.
    flushBottom: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val zoom = LocalZoom.current
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        val short = maxHeight < (420 * zoom).dp
        val scroll = Modifier.verticalScroll(key(page) { rememberScrollState() })
        Column(Modifier.widthIn(max = menuWidth(wide)).fillMaxSize()
            .then(if (short) scroll else Modifier)
            .padding(horizontal = if (board) 14.dp else 16.dp)
            .padding(top = if (board) 18.dp else 12.dp, bottom = if (flushBottom) 0.dp else if (board) 30.dp else 20.dp)) {
            // Top aligned so a taller title never moves Back or the icons between screens.
            val gap = Arrangement.spacedBy(if (board) 12.dp else 8.dp)
            val control = controlSize(board)
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = gap) {
                MenuControl("Back", R.drawable.menu_back, board, Gold, click = back)
                Column(Modifier.weight(1f).heightIn(min = control).padding(horizontal = if (board) 0.dp else 6.dp),
                    verticalArrangement = Arrangement.Center) {
                    val size = if (status == null) (if (board) 42 else 36) else (if (board) 34 else 26)
                    if (title != null) BoxWithConstraints {
                        MenuTitle(title, oneLineSize(title, size.sp, constraints.maxWidth),
                            if (status == null) Gold else Cream)
                    }
                    status?.invoke()
                }
                Row(Modifier.heightIn(min = control), horizontalArrangement = gap,
                    verticalAlignment = Alignment.CenterVertically, content = actions)
            }
            Column((if (short) Modifier else Modifier.weight(1f).then(scroll))
                .fillMaxWidth().padding(top = 16.dp, bottom = if (flushBottom) 0.dp else 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (board) 20.dp else 16.dp),
                content = content)
            Column(verticalArrangement = Arrangement.spacedBy(if (board) 16.dp else 14.dp), content = footer)
        }
    }
}

private fun titleStyle(size: TextUnit) = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black,
    fontSize = size, lineHeight = size * 1.15f)

/** Shrinks a slightly long title onto one line. A much longer one keeps its size and wraps. */
internal fun titleScale(natural: Int, available: Int): Float {
    val scale = available.toFloat() / natural
    return if (scale >= 1f || scale < .7f) 1f else scale
}

@Composable
private fun oneLineSize(title: String, size: TextUnit, available: Int): TextUnit {
    val style = LocalTextStyle.current.merge(titleStyle(size))
    val width = rememberTextMeasurer().measure(title, style, softWrap = false, maxLines = 1).size.width
    // The outline draws past the letters.
    val outline = with(LocalDensity.current) { 4.dp.roundToPx() }
    return size * titleScale(width + outline, available)
}

@Composable
internal fun MenuTitle(title: String, size: TextUnit, color: Color) {
    val style = titleStyle(size)
    val density = LocalDensity.current
    Box(Modifier.semantics { heading() }) {
        Text(title, Modifier.clearAndSetSemantics { }, color = Plum, style = style.copy(
            drawStyle = Stroke(with(density) { 4.dp.toPx() }, join = StrokeJoin.Round),
            shadow = Shadow(Plum, Offset(0f, with(density) { 3.dp.toPx() }))))
        Text(title, color = color, style = style)
    }
}

private fun controlSize(board: Boolean) = if (board) 64.dp else 48.dp

@Composable
fun MenuControl(label: String, icon: Int, board: Boolean, color: Color = Cream,
                enabled: Boolean = true, click: () -> Unit) {
    Button(click, Modifier.size(controlSize(board)), enabled = enabled,
        shape = CircleShape, border = BorderStroke(3.dp, Plum), contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = Cream)) {
        Image(painterResource(icon), label, Modifier.fillMaxSize(.56f),
            alpha = if (enabled) 1f else .5f)
    }
}

@Composable
fun MenuAction(text: String, color: Color = Gold, icon: Int? = null,
               enabled: Boolean = true, click: () -> Unit) {
    val zoom = LocalZoom.current
    Button(click, Modifier.fillMaxWidth().heightIn(min = (56 * zoom).dp), enabled = enabled,
        contentPadding = PaddingValues(horizontal = (14 * zoom).dp, vertical = 8.dp),
        border = BorderStroke(3.dp, Plum), colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = Cream)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (icon != null) Image(painterResource(icon), null,
                Modifier.align(Alignment.CenterStart).size((24 * zoom).dp))
            Box(Modifier.padding(horizontal = if (icon == null) 0.dp else (26 * zoom).dp)) {
                Label(text, 19, title = true, lines = Int.MAX_VALUE)
            }
        }
    }
}
