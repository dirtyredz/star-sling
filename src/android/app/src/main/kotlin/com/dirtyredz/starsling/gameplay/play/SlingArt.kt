package com.dirtyredz.starsling.gameplay.play

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.game.PlayfieldGeometry
import com.dirtyredz.starsling.gameplay.game.RunEngine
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

internal enum class LauncherStyle(val id: String, val base: Color, val accent: Color) {
    StarSling("launcher.star-sling", Color(0xff7850e8), Color(0xff21decc)),
    Sunstrike("launcher.sunstrike", Color(0xffef574d), Gold),
    IceShard("launcher.ice-shard", Color(0xff167eb7), Color(0xff78f0cd)),
    Moonbeam("launcher.moonbeam", Color(0xff9b44d8), Color(0xffff8ecb))
}

internal class SlingArt(private val style: LauncherStyle = LauncherStyle.StarSling) {
    private val cord = Path()
    private val arrow = Path()
    private val badge = when (style) {
        LauncherStyle.StarSling -> starPath(Offset.Zero, 24f)
        LauncherStyle.Sunstrike -> path("M0 -22L7 -7L19 -10L-3 23L-3 6L-17 10Z")
        LauncherStyle.IceShard -> path("M0 -23L20 0L0 23L-20 0Z")
        LauncherStyle.Moonbeam -> emblemStar(Offset(10f, -7f), 10f)
    }
    private val badgeStroke = Stroke(when (style) {
        LauncherStyle.StarSling -> 24f * .12f
        LauncherStyle.Moonbeam -> 1.3f
        else -> 3f
    })
    private val wing = when (style) {
        LauncherStyle.StarSling -> null
        LauncherStyle.Sunstrike -> path("M53 -20Q78 -18 93 -55L78 -49L91 -77L62 -59Z")
        LauncherStyle.IceShard -> path("M41 -14L78 -73L88 -35L59 -6Z")
        LauncherStyle.Moonbeam -> path("M43 -5L87 -49L79 -18Z")
    }
    private val inset = when (style) {
        LauncherStyle.StarSling -> null
        LauncherStyle.Sunstrike -> path("M63 -30L80 -47L66 -41Z") to Color(0xffff6543)
        LauncherStyle.IceShard -> path("M57 -20L78 -57L72 -30Z") to Color(0xff258bc8)
        LauncherStyle.Moonbeam -> emblemStar(Offset(60f, -26f), 13f) to Gold
    }
    private val starOutline = Stroke(1.69f)
    private val rim = Stroke(10f, cap = StrokeCap.Round)
    private val pink = Stroke(4f, cap = StrokeCap.Round)
    private val outline = Stroke(4f)
    private val fork = listOf(Stroke(32f) to Plum, Stroke(22f) to style.base, Stroke(9f) to style.accent)
    private val left = Offset(-65f, -62f)
    private val right = Offset(65f, -62f)

    fun sling(scope: DrawScope, midpoint: Float) = with(scope) {
        for ((stroke, color) in fork) {
            drawArc(color, 0f, 180f, false, Offset(-65f, -127f), Size(130f, 130f), style = stroke)
        }
        if (style == LauncherStyle.StarSling) medallion()

        cord.reset()
        cord.moveTo(left.x, left.y)
        cord.quadraticTo(0f, 2f * midpoint - left.y, right.x, right.y)
        drawPath(cord, Plum, style = rim)
        drawPath(cord, Color(0xffff487f), style = pink)
        if (wing != null) {
            ornament(wing)
            scale(-1f, 1f, Offset.Zero) { ornament(wing) }
        }
        tip(left)
        tip(right)
        if (style != LauncherStyle.StarSling) medallion()
    }

    private fun DrawScope.ornament(shape: Path) {
        drawPath(shape, if (style == LauncherStyle.Moonbeam) Color(0xffff98cd) else style.accent)
        drawPath(shape, Plum, style = outline)
        inset?.let { (detail, color) ->
            drawPath(detail, color)
            if (style == LauncherStyle.Moonbeam) drawPath(detail, Plum, style = starOutline)
        }
    }

    private fun DrawScope.medallion() {
        drawCircle(Plum, 34f, Offset.Zero)
        drawCircle(if (style == LauncherStyle.StarSling) Color(0xff7154de) else style.base,
            if (style == LauncherStyle.StarSling) 29f else 28f, Offset.Zero)
        if (style == LauncherStyle.Moonbeam) {
            drawCircle(Cream, 19f, Offset.Zero)
            drawCircle(style.base, 16f, Offset(7f, -6f))
        }
        drawPath(badge, if (style == LauncherStyle.IceShard) style.accent else Gold)
        drawPath(badge, Plum, style = badgeStroke)
        if (style == LauncherStyle.IceShard) drawCircle(Cream, 6f, Offset.Zero)
    }

    private fun DrawScope.tip(center: Offset) {
        drawCircle(Plum, 18f, center)
        drawCircle(style.accent, 14f, center)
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
            drawLine(if (style == LauncherStyle.StarSling) Color(0xff8875ee) else style.base,
                Offset(0f, 30f), Offset(0f, length - 21f), 4f)
        }
    }
}
