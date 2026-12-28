package com.dirtyredz.starsling.gameplay.play

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.LocalZoom
import com.dirtyredz.starsling.Plum
import com.dirtyredz.starsling.players.pictures.PlayerPicture

@Composable
fun PlayerPictureArt(picture: PlayerPicture, diameter: Int, describe: Boolean = true) {
    val drawing = remember(picture) { drawingFor(picture) }
    Canvas(Modifier.size((diameter * LocalZoom.current).dp).semantics {
        if (describe) contentDescription = picture.name
    }) {
        withTransform({
            translate(center.x, center.y)
            scale(size.minDimension / 100f, size.minDimension / 100f, Offset.Zero)
            rotate(drawing.rotation, Offset.Zero)
        }) {
            for (layer in drawing.layers) {
                layer.fill?.let { drawPath(layer.shape, it) }
                layer.outline?.let {
                    drawPath(layer.shape, it, style = Stroke(layer.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

private class Drawing(val rotation: Float, val layers: List<Layer>)
private class Layer(val shape: Path, val fill: Color?, val outline: Color?, val width: Float)

private fun path(data: String, fill: Color?, outline: Color? = null, width: Float = 5.5f) =
    Layer(PathParser().parsePathString(data).toPath(), fill, outline, width)

private fun disc(x: Float, y: Float, radius: Float, fill: Color, outline: Color? = null, width: Float = 5.5f) =
    Layer(Path().apply { addOval(Rect(Offset(x, y), radius)) }, fill, outline, width)

private fun MutableList<Layer>.smile(x: Float, y: Float, scale: Float) {
    for (side in listOf(-1, 1)) {
        add(disc(x + side * 20 * scale, y + 9 * scale, 5 * scale, Color(0xffff7797)))
        add(disc(x + side * 13 * scale, y, 4.6f * scale, Plum))
        add(disc(x + (side * 13 - 1) * scale, y - 1.5f * scale, 1.5f * scale, Color.White))
    }
    val mouth = Path().apply {
        moveTo(x - 5 * scale, y + 6 * scale)
        quadraticTo(x, y + 14 * scale, x + 5 * scale, y + 6 * scale)
    }
    add(Layer(mouth, null, Plum, 3.3f * scale))
}

// The approved mockups use a 100-unit coordinate system centered on each badge.
private fun drawingFor(picture: PlayerPicture) = when (picture) {
    PlayerPicture.Fox -> Drawing(0f, listOf(
        path("M-39 -42L-11 -26Q0 -29 11 -26L39 -42L35 -6L44 9L0 43L-44 9L-35 -6Z", Color(0xffff7726), Plum),
        path("M-32 -31L-15 -22L-30 -13ZM32 -31L15 -22L30 -13Z", Plum),
        path("M-41 9Q-14 3 0 27Q14 3 41 9L0 40Z", Color(0xfffff6db)),
        path("M-30 -7L-7 1Q-20 12 -30 -7M30 -7L7 1Q20 12 30 -7M-10 23Q0 19 10 23L0 34Z", Plum),
    ))
    PlayerPicture.Orbit -> Drawing(-25f, listOf(
        disc(0f, 0f, 35f, Color(0xff8052ed), Plum),
        path("M-31 -11Q-18 -41 13 -30L25 -21H-10Q-18 -21 -18 -16T-10 -11H7Q15 -11 15 -6T7 -1H-32Z", Color(0xffc59aff)),
        path("M-29 15H29Q5 48 -29 15", Color(0xff5032ad)),
        path("M-35 -11C-70 -4 -58 17 0 17S70 -4 35 -11L35 -2C66 7 -66 7 -35 -2Z", Color(0xffffcb39), Plum),
        path("M42 -37L46 -28L55 -24L46 -20L42 -11L38 -20L29 -24L38 -28Z", Color(0xffffcb39)),
    ))
    PlayerPicture.DJ -> Drawing(0f, listOf(
        path("M-41 40Q-38 21 0 21T41 40Z", Color(0xff614297), Plum),
        path("M-12 16V28Q0 43 12 28V16Z", Color(0xffb96243), Plum),
        path("M-29 -15Q-26 -40 0 -40T29 -15L25 10Q0 46 -25 10Z", Color(0xffe99159), Plum),
        path("M-32 -3Q-47 -35 -25 -35Q-17 -50 0 -43Q24 -53 30 -32Q44 -26 31 -2L19 -21Q0 -12 -17 -20Z", Plum),
        path("M-27 -8H27L21 7H6L0 0L-6 7H-21Z", Color(0xff27e7cd)),
        path("M-4 15L5 13", null, Color(0xfffff6db), 4f),
        path("M-30 -11H-36Q-43 -11 -43 -4V8Q-43 15 -36 15H-30ZM30 -11H36Q43 -11 43 -4V8Q43 15 36 15H30Z", Color(0xffffbe28), Plum),
    ))
    PlayerPicture.Shark -> Drawing(-12f, listOf(
        path("M-41 28Q-41 6 -24 -10Q-23 -27 -35 -39Q-8 -39 2 -22Q36 -25 47 -3L27 9L36 24Q27 35 -12 32L-32 40L-29 28Z", Color(0xff339aff), Plum),
        path("M-24 27Q-5 -1 43 -3L24 8L33 23Q24 32 -11 29Z", Color(0xffe6ffff)),
        path("M-3 7L44 -3L23 18Z", Plum),
        path("M5 7L14 4L12 11ZM17 4L27 2L22 10Z", Color.White),
        path("M2 -17L23 -11Q7 -1 2 -17", Plum),
        path("M-23 2L-26 12M-14 -3L-17 7", null, Plum, 4f),
    ))
    PlayerPicture.Arcade -> Drawing(0f, listOf(
        path("M-28 8H28L44 24V40H-44V24Z", Color(0xffff437c), Plum),
        path("M-28 8H28L44 24H-44Z", Color(0xffffbc34), Plum),
        path("M-18 -20H-7V14H-18Z", Color.White, Plum),
        disc(-13f, -24f, 19f, Color(0xffff437c), Plum),
        path("M-23 -26Q-21 -33 -15 -33", null, Color.White, 5f),
        path("M12 11H22", null, Plum, 9f),
        path("M12 9H22", null, Color(0xff49ffdd), 5f),
        path("M-31 32H-16", null, Plum, 4f),
    ))
    PlayerPicture.Hawk -> Drawing(0f, listOf(
        path("M10 -17Q49 -17 43 15L28 7L12 17L-10 3Z", Color(0xffffbd26), Plum),
        path("M-42 -16L-24 -17Q3 -47 29 -16L12 -6Q28 7 6 23L7 39L-13 27L-33 36L-28 16L-44 19L-32 0Z", Color(0xfffff5d8), Plum),
        path("M-36 -13L-13 -13L-18 3L-6 1L-18 20L-29 30L-24 12L-38 15L-28 0Z", Color(0xff9e84de)),
        path("M-11 -18L15 -7Q-6 9 -11 -18Z", Color(0xffffbf1e), Plum),
        disc(3f, -8f, 4f, Plum),
    ))
    PlayerPicture.Rocket -> Drawing(40f, listOf(
        path("M-12 22Q-16 38 0 51Q16 38 12 22Z", Color(0xffff8329), Plum),
        path("M-6 27L0 42L6 27Z", Color(0xfffff299)),
        path("M-16 -5Q-40 6 -37 35L-10 19H10L37 35Q40 6 16 -5Z", Color(0xffff4167), Plum),
        path("M0 -53Q-32 -23 -15 24H15Q32 -23 0 -53Z", Color(0xfffff7e6), Plum),
        path("M0 -53Q-11 -42 -16 -26H16Q11 -42 0 -53Z", Color(0xffff4167), Plum),
        disc(0f, -5f, 11f, Color(0xff2ddedb), Plum),
        path("M-13 16H13", null, Plum),
    ))
    PlayerPicture.Ninja -> Drawing(0f, listOf(
        path("M-22 -16L-46 -31L-42 -13L-28 -8L-50 2L-32 10L-18 -4Z", Color(0xfffa365e), Plum),
        path("M-31 8Q-31 -41 4 -41T39 8Q39 28 4 43Q-31 28 -31 8Z", Color(0xff4e419b), Plum),
        path("M-31 -16Q0 -25 38 -16L40 -3H-32Z", Color(0xfffa365e), Plum),
        path("M-26 -2H36L32 11L10 19L-20 12Z", Color(0xffffc185), Plum),
        path("M-14 1L4 4Q-4 16 -14 1M31 1L15 4Q25 16 31 1M-26 13L9 11L34 14Q32 26 4 40Z", Plum),
    ))
    PlayerPicture.Prism -> Drawing(0f, listOf(
        path("M-45 -12L-25 -35H25L45 -12L0 42Z", Color(0xff22d8cd), Plum),
        path("M-45 -12L-25 -35L-15 -12L0 -35L15 -12Z", Color(0xffafffec), Plum),
        path("M15 -12H45L0 42Z", Color(0xff148bcc), Plum),
        path("M-15 -12H15L0 42Z", Color(0xff65ffec), Plum),
        path("M27 -46L32 -33L45 -28L32 -23L27 -10L22 -23L9 -28L22 -33Z", Color(0xffffde43), Plum),
    ))
    PlayerPicture.Viper -> Drawing(0f, listOf(
        path("M-14 41Q-10 28 -29 10C-69 -31 -18 -42 0 -40C18 -42 69 -31 29 10Q10 28 14 41Z", Color(0xff94dc39), Plum),
        path("M-38 -21L-18 -10L-23 0L-39 -11ZM38 -21L18 -10L23 0L39 -11Z", Color(0xff268e61)),
        path("M-12 39V14H12V39Z", Color(0xffffe45d), Plum),
        path("M-28 -17Q0 -35 28 -17L17 10Q0 25 -17 10Z", Color(0xff94dc39), Plum),
        path("M-23 -15L-5 -7Q-17 4 -23 -15M23 -15L5 -7Q17 4 23 -15M-12 6H12L0 14Z", Plum),
        path("M0 12V26L-6 32M0 26L6 32", null, Color(0xffed225e)),
    ))
    PlayerPicture.Racer -> Drawing(0f, listOf(
        path("M-40 19C-50 -55 30 -59 39 -13L35 7L43 26L4 39L-33 31Z", Color(0xffff3958), Plum),
        path("M-38 1Q-36 -29 -8 -36L-20 -15L-9 -15L-33 15L-29 1Z", Color(0xffffdb31)),
        path("M-13 -14H41L36 7L12 13L-8 6Z", Plum),
        path("M-7 -10H37L33 3L13 8L-3 3Z", Color(0xff32e0e4)),
        path("M15 -10H25L14 7L6 5Z", Color(0xffe3fffa)),
        disc(-11f, -3f, 8f, Color(0xfffff3db), Plum),
        path("M23 21L35 17", null, Plum),
    ))
    PlayerPicture.Storm -> Drawing(0f, listOf(
        path("M-27 19C-54 19 -53 -17 -29 -17C-22 -49 20 -49 27 -18C54 -18 54 19 28 19Z", Color(0xff9573fa), Plum),
        path("M-19 -19Q-15 -30 -3 -30", null, Color(0xffded6ff), 5f),
        path("M-1 -11H22L7 7H24L-13 46L-6 20H-24Z", Color(0xffffda33), Plum),
    ))
    PlayerPicture.Heart -> Drawing(0f, buildList {
        add(path("M0 40C-77 -8 -32 -59 0 -24C32 -59 77 -8 0 40Z", Color(0xffff5082), Plum, 5.5f))
        add(path("M-31 -15Q-30 -25 -20 -25", null, Color(0xfffff6ec), 6f))
        smile(0f, -3f, 1f)
    })
    PlayerPicture.Bunny -> Drawing(0f, buildList {
        add(path("M-27 -14C-53 -61 -14 -60 -9 -20H9C14 -60 53 -61 27 -14C50 2 42 37 0 37S-50 2 -27 -14Z", Color(0xfffff9ec), Plum, 5.5f))
        add(path("M-24 -34L-19 -22M24 -34L19 -22", null, Color(0xffff93ab), 7f))
        smile(0f, 6f, 1f)
    })
    PlayerPicture.Bloom -> Drawing(0f, buildList {
        repeat(6) { i ->
            val angle = Math.toRadians(i * 60.0)
            add(disc(26f * kotlin.math.sin(angle).toFloat(), -26f * kotlin.math.cos(angle).toFloat(),
                17f, Color(0xffff99cf), Plum, 5f))
        }
        add(disc(0f, 0f, 24f, Color(0xffffcf45), Plum, 5f))
        smile(0f, -2f, 0.76f)
    })
    PlayerPicture.Kitten -> Drawing(0f, buildList {
        add(path("M-36 2L-37 -34L-13 -21Q0 -24 13 -21L37 -34L36 2Q46 36 0 36T-36 2Z", Color(0xffbca0ff), Plum, 5.5f))
        add(path("M-30 -24L-19 -17L-30 -11ZM30 -24L19 -17L30 -11Z", Color(0xffff85a8)))
        smile(0f, 4f, 1f)
        add(path("M-28 8L-46 5M-27 15L-44 19M28 8L46 5M27 15L44 19", null, Plum, 4f))
    })
    PlayerPicture.Berry -> Drawing(0f, buildList {
        add(path("M0 42C-24 41 -73 -33 0 -27C73 -33 24 41 0 42Z", Color(0xffff596c), Plum, 5.5f))
        add(path("M0 -15Q-34 -5 -26 -30L-10 -28Q0 -56 10 -28L26 -30Q34 -5 0 -15Z", Color(0xff83e677), Plum, 5.5f))
        smile(0f, 1f, 1f)
        add(path("M-10 21V24M10 21V24M0 27V30", null, Color(0xffffe897), 4f))
    })
    PlayerPicture.Bee -> Drawing(-12f, buildList {
        add(disc(-13f, -23f, 16f, Color(0xffacffff), Plum, 5f))
        add(disc(13f, -23f, 16f, Color(0xffacffff), Plum, 5f))
        add(path("M-42 3Q-42 -18 -6 -18H11C55 -18 54 34 11 34H-6Q-42 34 -42 3Z", Color(0xffffcf45), Plum, 5.5f))
        add(path("M-19 -13Q-30 9 -17 28M-3 -12Q-12 8 -1 30", null, Plum, 8f))
        smile(18f, 4f, 0.72f)
    })
}
