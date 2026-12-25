package com.dirtyredz.starsling.play

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.PlayfieldGeometry
import com.dirtyredz.starsling.game.RunEngine
import kotlin.math.PI
import kotlin.math.cos

private fun ease(from: Float, to: Float, fraction: Double) =
    (from + (to - from) * (1 - cos(PI * fraction)) / 2).toFloat()

internal fun drawMidpoint(aimMs: Double) =
    if (aimMs >= 400) -36f else ease(-53f, -36f, aimMs / 400)

internal fun stringMidpoint(drawY: Float, flightMs: Double) = when {
    flightMs < 73 -> ease(drawY, -79f, flightMs / 73)
    flightMs < 166 -> ease(-79f, -46f, (flightMs - 73) / 93)
    flightMs < 249 -> ease(-46f, -57f, (flightMs - 166) / 83)
    flightMs < 340 -> ease(-57f, -52f, (flightMs - 249) / 91)
    flightMs < 450 -> ease(-52f, -53f, (flightMs - 340) / 110)
    else -> -53f
}

internal fun needleLength(drawY: Float, flightMs: Double): Float {
    val length = PlayfieldGeometry.arrowLength
    // Only blend away the initial tail adjustment. The tip moves from the first flight frame.
    return if (flightMs >= 73) length else ease(RunEngine.start + drawY, length, flightMs / 73)
}

internal class SlingArt {
    private val cord = Path()
    private val arrow = Path()
    private val badge = starPath(Offset.Zero, 24f)
    private val badgeStroke = Stroke(24f * .12f)
    private val rim = Stroke(10f, cap = StrokeCap.Round)
    private val pink = Stroke(4f, cap = StrokeCap.Round)
    private val outline = Stroke(4f)
    private val fork = listOf(Stroke(32f) to Plum, Stroke(22f) to Color(0xff7850e8), Stroke(9f) to jewels[1])
    private val left = Offset(-65f, -62f)
    private val right = Offset(65f, -62f)

    fun sling(scope: DrawScope, midpoint: Float) = with(scope) {
        for ((stroke, color) in fork) {
            drawArc(color, 0f, 180f, false, Offset(-65f, -127f), Size(130f, 130f), style = stroke)
        }
        drawCircle(Plum, 34f, Offset.Zero)
        drawCircle(Color(0xff7154de), 29f, Offset.Zero)
        drawPath(badge, Gold)
        drawPath(badge, Plum, style = badgeStroke)

        cord.reset()
        cord.moveTo(left.x, left.y)
        cord.quadraticTo(0f, 2f * midpoint - left.y, right.x, right.y)
        drawPath(cord, Plum, style = rim)
        drawPath(cord, Color(0xffff487f), style = pink)
        tip(left)
        tip(right)
    }

    private fun DrawScope.tip(center: Offset) {
        drawCircle(Plum, 18f, center)
        drawCircle(jewels[1], 14f, center)
        drawCircle(Cream, 5f, center - Offset(4f, 5f))
    }

    fun needle(scope: DrawScope, distance: Float, drawY: Float, flightMs: Double) = with(scope) {
        val length = needleLength(drawY, flightMs)
        translate(0f, -distance) {
            arrow.reset()
            arrow.moveTo(0f, 0f)
            arrow.lineTo(10f, length - 23f)
            arrow.lineTo(0f, length)
            arrow.lineTo(-10f, length - 23f)
            arrow.close()
            drawPath(arrow, Cream)
            drawPath(arrow, Plum, style = outline)
            drawLine(Color(0xff8875ee), Offset(0f, 30f), Offset(0f, length - 21f), 4f)
        }
    }
}
