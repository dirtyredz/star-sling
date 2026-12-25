package com.dirtyredz.starsling.play

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.Difficulty
import kotlin.math.*

val jewels = listOf(Color(0xffff4784), Color(0xff21decc), Color(0xffff9826),
    Color(0xffb27aff), Color(0xff45bdff), Color(0xffff705d), Color(0xff98dd50))

internal fun starPath(center: Offset, radius: Float): Path {
    val path = Path()
    repeat(10) {
        val r = if (it % 2 == 0) radius else radius * .52f
        val x = center.x + (sin(it * PI / 5) * r).toFloat()
        val y = center.y - (cos(it * PI / 5) * r).toFloat()
        if (it == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

fun DrawScope.star(center: Offset, radius: Float, color: Color) {
    val path = starPath(center, radius)
    drawPath(path, color)
    drawPath(path, Plum, style = Stroke(radius * .12f))
}

private fun DrawScope.face() {
    for (side in listOf(-1f, 1f)) {
        val eye = Offset(16 * side, 4f)
        drawCircle(Plum, 4.5f, eye)
        drawCircle(Color.White, 1.6f, eye - Offset(1f, 2f))
        drawCircle(Color(0x99ff6589), 6f, Offset(23 * side, 13f))
    }
    drawArc(Plum, 15f, 150f, false, Offset(-8f, 2f), Size(16f, 15f), style = Stroke(3.5f))
}

private const val artRadius = 50f

fun DrawScope.balloon(index: Int) {
    scale(Difficulty.radius(index) / artRadius, Offset.Zero) { balloonArt(index) }
}

private fun DrawScope.balloonArt(index: Int) {
    val color = jewels[index % jewels.size]
    drawLine(Plum, Offset(0f, 44f), Offset(0f, 54f), 9f)
    drawCircle(Brush.radialGradient(listOf(Cream, color, Color(0xff95206c)),
        Offset(-19f, -25f), 97f), artRadius, Offset.Zero)
    drawCircle(Plum, artRadius - 2f, Offset.Zero, style = Stroke(4f))
    drawArc(Color.White, 192f, 57f, false, Offset(-39f, -39f), Size(78f, 78f),
        style = Stroke(7f, cap = StrokeCap.Round))
    drawCircle(Color.White, 3f, Offset(-38f, 3f))
    face()
}
