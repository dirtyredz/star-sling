package com.dirtyredz.starsling.play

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

private val highStars = listOf(
    Offset(126f, 32f), Offset(276f, 62f), Offset(50f, 142f), Offset(332f, 181f),
    Offset(134f, 206f), Offset(375f, 283f), Offset(86f, 304f), Offset(283f, 258f),
    Offset(29f, 235f), Offset(302f, 393f), Offset(110f, 461f), Offset(52f, 91f)
)

@Composable
internal fun Sky() {
    Spacer(Modifier.fillMaxSize().graphicsLayer().drawWithCache {
        val sx = size.width / 412f
        val sy = size.height / 915f
        val unit = size.minDimension / 412f
        val star = PathParser().parsePathString(
            "M0 -10L3 -4 9.5 -3 5 2 6 8 0 5 -6 8 -5 2 -9.5 -3 -3 -4Z"
        ).toPath()
        val outline = Stroke(1.3f, join = StrokeJoin.Round)
        val cream = Color(0xfffff9ec)
        val gradient = Brush.verticalGradient(
            0f to Color(0xff4631ab), .333f to Color(0xff8562ed),
            .667f to Color(0xfff49acb), 1f to Color(0xffffbd9f)
        )
        val clouds = PathParser().parsePathString(
            "M-5 760Q52 752 75 804Q120 793 148 836Q214 811 254 842Q277 792 328 807Q353 750 417 760V920H-5Z"
        ).toPath()
        onDrawBehind {
            drawRect(gradient)
            repeat(84) { i ->
                if (i % 7 != 0) {
                    val center = Offset(size.width * (i * 37 % 89) / 89, size.height * (i * 67 % 97) / 97)
                    drawCircle(cream.copy(alpha = .62f), (1 + i % 3 * .35f) * unit, center)
                }
            }
            highStars.forEachIndexed { i, center ->
                translate(center.x * sx, center.y * sy) {
                    scale(.75f * unit, Offset.Zero) {
                        drawPath(star, if (i % 2 == 0) Color(0xffffcf45) else cream)
                        drawPath(star, Plum, style = outline)
                    }
                }
            }
            scale(sx, sy, Offset.Zero) {
                drawPath(clouds, Color(0xffffcdd0))
                translate(top = 42f) { drawPath(clouds, Color(0xffffe4c8)) }
                translate(top = 84f) { drawPath(clouds, cream) }
            }
        }
    })
}
