package com.dirtyredz.starsling.gameplay.play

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
import com.dirtyredz.starsling.gameplay.game.*
import kotlin.math.*

// Include bursts whose centers have scrolled past either edge.
internal const val burstOverscan = 110f

@Composable
internal fun PlayfieldCanvas(
    run: RunEngine,
    frame: () -> Long,
    launcher: LauncherStyle = LauncherStyle.StarSling,
    balloons: BalloonStyle = BalloonStyle.Smiles,
    displayed: (Double) -> Unit
) {
    val art = remember(launcher) { SlingArt(launcher) }
    val balloonArt = remember(balloons) { BalloonArt(balloons) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    Canvas(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        frame()
        val view = PlayfieldGeometry.View(size.width, size.height, origin.x, origin.y)
        run.view = view
        val lane = PlayfieldGeometry(view, run)
        val angle = run.angle
        val drawY = drawMidpoint(run.aimElapsedNanos / 1e6)
        val flightMs = run.flightElapsedNanos / 1e6
        displayed(angle)
        fun inLane(draw: DrawScope.() -> Unit) = withTransform({
            translate(lane.pivotX, lane.pivotY)
            scale(lane.scale, lane.scale, Offset.Zero)
        }, draw)
        clipRect(top = lane.stackTop) {
            inLane {
                for (i in 0 until Difficulty.count) {
                    if (!lane.shouldDrawBalloon(i, burstOverscan)) continue
                    translate(0f, -Difficulty.distance(i)) {
                        val travel = run.travelSinceHit(i)
                        if (travel < 0f) balloonArt.draw(this, i)
                        else if (travel < 240f) burst(i, travel / 240f)
                    }
                }
                drawArc(Cream.copy(.7f), -122f, 64f, false, Offset(-158f, -158f), Size(316f, 316f), style = Stroke(4f))
                rotate(angle.toFloat(), Offset.Zero) { art.sling(this, stringMidpoint(drawY, flightMs)) }
            }
        }
        // Unclipped, so the departing arrow crosses the padding and leaves the screen.
        inLane {
            rotate(angle.toFloat(), Offset.Zero) { art.needle(this, run.tip, drawY, flightMs) }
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
