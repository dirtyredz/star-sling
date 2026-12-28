package com.dirtyredz.starsling.gameplay.play

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import com.dirtyredz.starsling.Plum
import kotlin.math.exp

private val highStars = listOf(
    Offset(126f, 32f), Offset(276f, 62f), Offset(50f, 142f), Offset(332f, 181f),
    Offset(134f, 206f), Offset(375f, 283f), Offset(86f, 304f), Offset(283f, 258f),
    Offset(29f, 235f), Offset(302f, 393f), Offset(110f, 461f), Offset(52f, 91f)
)

internal const val skyTravel = .10f

internal fun skyOffset(flightNanos: Long, height: Float): Float =
    height * skyTravel * (exp(-flightNanos / 2e9) - 1).toFloat()

@Composable
internal fun Sky(scene: SkyScene, preview: Boolean = false, flightNanos: () -> Long = { 0L }) {
    Spacer(Modifier.fillMaxSize().graphicsLayer {
        translationY = skyOffset(flightNanos(), size.height)
    }.drawWithCache {
        val sx = size.width / sceneWidth
        val sy = size.height / sceneHeight
        val unit = size.minDimension / sceneWidth
        val star = PathParser().parsePathString(
            "M0 -10L3 -4 9.5 -3 5 2 6 8 0 5 -6 8 -5 2 -9.5 -3 -3 -4Z"
        ).toPath()
        val outline = Stroke(1.3f, join = StrokeJoin.Round)
        val cream = Color(0xfffff9ec)
        val stars = if (preview) listOf(Offset(52f, 139f), Offset(315f, 232f)) else highStars
        val gradient = scene.gradient()
        val landscape = if (preview && scene is StoreScene) scene.preview(size) else scene.scenery(size)
        onDrawBehind {
            drawRect(gradient)
            repeat(if (preview) 37 else 84) { i ->
                if (i % 7 != 0) {
                    val center = Offset(size.width * (i * 37 % 89) / 89, size.height * (i * 67 % 97) / 97)
                    drawCircle(cream.copy(alpha = .62f), (1 + i % 3 * .35f) * unit, center)
                }
            }
            stars.forEachIndexed { i, center ->
                translate(center.x * sx, center.y * sy) {
                    scale(.75f * unit, Offset.Zero) {
                        drawPath(star, if (i % 2 == 0) Color(0xffffcf45) else cream)
                        drawPath(star, Plum, style = outline)
                    }
                }
            }
            landscape()
        }
    })
}
