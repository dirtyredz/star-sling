package com.dirtyredz.starsling.play

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.*
import kotlin.math.*

@Composable
fun PlayfieldCanvas(run: RunEngine, frame: () -> Long, praise: () -> Float, displayed: (Double) -> Unit) {
    Canvas(Modifier.fillMaxSize()) {
        frame()
        val lane = PlayfieldGeometry(size.width, size.height)
        val angle = run.angle
        displayed(angle)
        withTransform({
            translate(lane.pivotX, lane.pivotY)
            scale(lane.scale, lane.scale, Offset.Zero)
        }) {
            val target = -Difficulty.distance
            for (i in 0 until min(4, Difficulty.count - run.balloon)) {
                translate(0f, target - (i + 1 - run.advance) * 114f) { balloon(run.balloon + i) }
            }
            val t = praise()
            if (t < 1f) {
                repeat(24) { i ->
                    val direction = i * PI / 12
                    val r = (60 + i % 5 * 22) * t
                    star(Offset((cos(direction) * r).toFloat(), target + (sin(direction) * r).toFloat() + 110 * t * t),
                        13 * (1 - t), jewels[i % jewels.size])
                }
            }
            drawArc(Cream.copy(.7f), -122f, 64f, false, Offset(-158f, -158f), Size(316f, 316f), style = Stroke(4f))
            rotate(angle.toFloat(), Offset.Zero) {
                if (run.stage == Stage.Aim) {
                    repeat(5) { drawCircle(Cream, 3f, Offset(0f, -167f - 19 * it)) }
                    needle(145f)
                }
                sling()
            }
            if (run.stage == Stage.Flight) rotate(run.shot.toFloat(), Offset.Zero) {
                val end = if (Difficulty.hits(run.shot, run.balloon)) Difficulty.distance else Difficulty.distance + 70
                needle(145 + (end - 145) * run.flight)
            }
        }
    }
}

private fun DrawScope.sling() {
    for ((width, color) in listOf(32f to Plum, 22f to Color(0xff7850e8), 9f to jewels[1])) {
        drawLine(color, Offset.Zero, Offset(0f, 46f), width)
        drawArc(color, 0f, 180f, false, Offset(-65f, -127f), Size(130f, 130f), style = Stroke(width))
    }
    for (x in listOf(-65f, 65f)) {
        val tip = Offset(x, -62f)
        drawLine(Plum, tip, Offset(0f, -42f), 12f)
        drawLine(jewels[0], tip, Offset(0f, -42f), 5f)
        drawCircle(Plum, 18f, tip)
        drawCircle(jewels[1], 14f, tip)
        drawCircle(Cream, 5f, tip - Offset(4f, 5f))
    }
    drawCircle(Plum, 34f, Offset.Zero)
    drawCircle(Color(0xff7154de), 29f, Offset.Zero)
    star(Offset.Zero, 24f, Gold)
}

private fun DrawScope.needle(distance: Float) {
    translate(0f, -distance) {
        val arrow = Path().apply {
            moveTo(0f, 0f)
            lineTo(10f, 80f)
            lineTo(0f, 103f)
            lineTo(-10f, 80f)
            close()
        }
        drawPath(arrow, Cream)
        drawPath(arrow, Plum, style = Stroke(4f))
        drawLine(Color(0xff8875ee), Offset(0f, 30f), Offset(0f, 82f), 4f)
    }
}
