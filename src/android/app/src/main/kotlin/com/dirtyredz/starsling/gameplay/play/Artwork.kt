package com.dirtyredz.starsling.gameplay.play

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.game.Difficulty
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

internal fun emblemStar(center: Offset, radius: Float): Path {
    val shape = Path()
    fun point(x: Float, y: Float) = shape.lineTo(center.x + x * radius, center.y + y * radius)
    shape.moveTo(center.x, center.y - radius)
    point(.3f, -.4f)
    point(.95f, -.3f)
    point(.5f, .2f)
    point(.6f, .8f)
    point(0f, .5f)
    point(-.6f, .8f)
    point(-.5f, .2f)
    point(-.95f, -.3f)
    point(-.3f, -.4f)
    shape.close()
    return shape
}

internal enum class BalloonStyle(val id: String) {
    Smiles("balloon.smiles"),
    Starburst("balloon.starburst"),
    Ripples("balloon.ripples"),
    Facets("balloon.facets")
}

private const val artRadius = 50f
internal fun balloonScale(index: Int) = Difficulty.radius(index) / artRadius

internal class BalloonArt(private val style: BalloonStyle = BalloonStyle.Smiles) {
    private val fills = jewels.map { color ->
        Brush.radialGradient(listOf(Cream, color, Color(0xff95206c)), Offset(-19f, -25f), 97f)
    }
    private val edge = Stroke(4f)
    private val shine = Stroke(7f, cap = StrokeCap.Round)
    private val smile = Stroke(3.5f)
    private val starOutline = Stroke(3.12f)
    private val marking: (DrawScope.() -> Unit)? = when (style) {
        BalloonStyle.Smiles -> null
        BalloonStyle.Starburst -> starburst()
        BalloonStyle.Ripples -> ripples()
        BalloonStyle.Facets -> facets()
    }

    fun draw(scope: DrawScope, index: Int) = with(scope) {
        scale(balloonScale(index), Offset.Zero) { body(this, index) }
    }

    fun body(scope: DrawScope, index: Int) = with(scope) {
        drawLine(Plum, Offset(0f, 44f), Offset(0f, 54f), 9f)
        drawCircle(fills[index % fills.size], artRadius, Offset.Zero)
        drawCircle(Plum, artRadius - 2f, Offset.Zero, style = edge)
        marking?.invoke(this)
        drawArc(Color.White, 192f, 57f, false, Offset(-39f, -39f), Size(78f, 78f), style = shine)
        drawCircle(Color.White, 3f, Offset(-38f, 3f))
        if (style == BalloonStyle.Smiles) face()
    }

    private fun DrawScope.face() {
        repeat(2) {
            val side = if (it == 0) -1f else 1f
            val eye = Offset(16 * side, 4f)
            drawCircle(Plum, 4.5f, eye)
            drawCircle(Color.White, 1.6f, eye - Offset(1f, 2f))
            drawCircle(Color(0x99ff6589), 6f, Offset(23 * side, 13f))
        }
        drawArc(Plum, 15f, 150f, false, Offset(-8f, 2f), Size(16f, 15f), style = smile)
    }

    private fun starburst(): DrawScope.() -> Unit {
        val star = emblemStar(Offset(0f, 2f), 24f)
        return {
            rotate(12f, Offset(0f, 2f)) {
                drawPath(star, Cream)
                drawPath(star, Plum, style = starOutline)
            }
            drawCircle(Cream, 4f, Offset(30f, -16f))
            drawCircle(Cream, 3f, Offset(-26f, 18f))
        }
    }

    private fun ripples(): DrawScope.() -> Unit {
        val wave = path("M-44 13Q-25 -6 0 10T44 -10L44 10Q25 39 -5 22T-36 28Z")
        val reflection = path("M-30 32Q-12 23 3 33T32 30Q5 59 -30 32")
        return {
            drawPath(wave, Cream)
            drawPath(reflection, Color(0x77ffffff))
        }
    }

    private fun facets(): DrawScope.() -> Unit {
        val shape = path("M-45 0L-23 -12L0 0L23 -12L45 0L24 15L0 0L-24 15Z " +
            "M-24 15L0 29L24 15L0 44Z M-23 -12L0 -38L23 -12L0 0Z")
        return { drawPath(shape, Color(0x99ffffff)) }
    }
}
