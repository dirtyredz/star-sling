package com.dirtyredz.starsling.store

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.*

internal val Mint = Color(0xff78f0cd)

@Composable
internal fun ItemPreview(item: Item, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(12.dp))) {
        when (item) {
            is Item.Picture -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PlayerPictureArt(item.picture, 128, describe = false)
            }
            is Item.Background -> Sky(item.scene, preview = true)
            is Item.Launcher -> {
                val art = remember(item) { SlingArt(item.style) }
                Studio(listOf(Color(0xff4130a2), Color(0xff885ade), Color(0xffd9a0ee))) {
                    translate(100f, 101f) {
                        scale(.72f, Offset.Zero) { art.sling(this, -36f) }
                    }
                }
            }
            is Item.Balloons -> {
                val art = remember(item) { BalloonArt(item.style) }
                Studio(listOf(Color(0xff1d407a), Color(0xff288eb7), Color(0xff8de1db))) {
                    fun balloon(x: Float, y: Float, index: Int, factor: Float, angle: Float) {
                        withTransform({
                            translate(x, y)
                            rotate(angle, Offset.Zero)
                            scale(factor, factor, Offset.Zero)
                        }) { art.body(this, index) }
                    }
                    balloon(47f, 76f, 1, .79f, -14f)
                    balloon(153f, 76f, 2, .79f, 14f)
                    balloon(100f, 62f, 0, .97f, 0f)
                }
            }
        }
    }
}

@Composable
private fun Studio(colors: List<Color>, draw: DrawScope.() -> Unit) {
    val gradient = remember(colors) { Brush.verticalGradient(colors) }
    Canvas(Modifier.fillMaxSize()) {
        drawRect(gradient)
        val unit = minOf(size.width / 200f, size.height / 132f)
        repeat(37) {
            drawCircle(Cream.copy(.6f), unit, Offset(size.width * (it * 37 % 89) / 89,
                size.height * (it * 67 % 97) / 97))
        }
        translate(center.x - 100 * unit, center.y - 66 * unit) {
            scale(unit, Offset.Zero) {
                star(Offset(25f, 25f), 6f, Gold)
                star(Offset(153f, 42f), 4f, Cream)
                draw()
            }
        }
    }
}
