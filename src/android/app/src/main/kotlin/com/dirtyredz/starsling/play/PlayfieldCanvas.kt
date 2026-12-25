package com.dirtyredz.starsling.play

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.*
import kotlin.math.*

@Composable
fun PlayfieldCanvas(run: RunEngine, frame: () -> Long, displayed: (Double) -> Unit) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    Canvas(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        frame()
        val view = PlayfieldGeometry.View(size.width, size.height, origin.x, origin.y)
        run.view = view
        val lane = PlayfieldGeometry(view, run)
        val angle = run.angle
        displayed(angle)
        fun inLane(draw: DrawScope.() -> Unit) = withTransform({
            translate(lane.pivotX, lane.pivotY)
            scale(lane.scale, lane.scale, Offset.Zero)
        }, draw)
        clipRect {
            inLane {
                for (i in 0 until Difficulty.count) {
                    val y = Difficulty.distance(i)
                    val screenY = lane.pivotY - y * lane.scale
                    val margin = 110f * lane.scale
                    if (screenY !in -margin..(size.height + margin)) continue
                    translate(0f, -y) {
                        val travel = run.travelSinceHit(i)
                        if (travel < 0f) balloon(i)
                        else if (travel < 240f) burst(i, travel / 240f)
                    }
                }
                drawArc(Cream.copy(.7f), -122f, 64f, false, Offset(-158f, -158f), Size(316f, 316f), style = Stroke(4f))
                rotate(angle.toFloat(), Offset.Zero) { sling() }
            }
        }
        // Unclipped, so the departing arrow crosses the padding and leaves the screen.
        inLane {
            rotate(angle.toFloat(), Offset.Zero) { needle(run.tip) }
        }
    }
}

private fun DrawScope.burst(index: Int, progress: Float) {
    repeat(8) { i ->
        val angle = i * PI / 4
        val r = Difficulty.radius(index) + 48f * progress
        star(Offset(cos(angle).toFloat() * r, sin(angle).toFloat() * r),
            13f * (1 - progress), if (i % 2 == 0) Gold else jewels[index % jewels.size])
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
            lineTo(0f, PlayfieldGeometry.arrowLength)
            lineTo(-10f, 80f)
            close()
        }
        drawPath(arrow, Cream)
        drawPath(arrow, Plum, style = Stroke(4f))
        drawLine(Color(0xff8875ee), Offset(0f, 30f), Offset(0f, 82f), 4f)
    }
}
