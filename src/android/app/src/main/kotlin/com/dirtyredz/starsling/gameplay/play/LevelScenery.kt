package com.dirtyredz.starsling.gameplay.play

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser

// The size the sky and landscapes are drawn for; viewports scale from it.
internal const val sceneWidth = 412f
internal const val sceneHeight = 915f
private const val sceneBottom = sceneHeight * (1f + skyTravel) + 2f

internal sealed interface SkyScene {
    val id: String
    fun gradient(): Brush
    /** [preview] asks for the card crop, where a scene has its own. */
    fun scenery(viewport: Size, preview: Boolean = false): DrawScope.() -> Unit
}

internal enum class Scene(
    override val id: String, val top: Long, val upper: Long, val lower: Long, val bottom: Long
) : SkyScene {
    SunsetClouds("background.sunset-clouds", 0xff4631ab, 0xff8562ed, 0xfff49acb, 0xffffbd9f),
    GlacierLake("background.glacier-lake", 0xff102d74, 0xff236abc, 0xff53d6d3, 0xffffe8ac),
    PeachCanyon("background.peach-canyon", 0xff762776, 0xffd85792, 0xffff966e, 0xffffd568),
    CrystalOrbit("background.crystal-orbit", 0xff251657, 0xff4433a7, 0xff9863df, 0xfff9a9ea),
    AuroraPines("background.aurora-pines", 0xff09385b, 0xff137990, 0xff61d5af, 0xfffceaa2),
    MidnightCity("background.midnight-city", 0xff101443, 0xff333080, 0xff6452c8, 0xffee8cb8);

    override fun gradient() = Brush.verticalGradient(
        0f to Color(top), .333f to Color(upper), .667f to Color(lower), 1f to Color(bottom)
    )

    override fun scenery(viewport: Size, preview: Boolean): DrawScope.() -> Unit {
        val draw = landscape()
        return { scale(viewport.width / sceneWidth, viewport.height / sceneHeight, Offset.Zero, draw) }
    }
}

private fun Scene.landscape(): DrawScope.() -> Unit = when (this) {
    Scene.SunsetClouds -> sunsetClouds()
    Scene.GlacierLake -> glacierLake()
    Scene.PeachCanyon -> peachCanyon()
    Scene.CrystalOrbit -> crystalOrbit()
    Scene.AuroraPines -> auroraPines()
    Scene.MidnightCity -> midnightCity()
}

internal fun path(data: String) = PathParser().parsePathString(data).toPath()
internal fun line(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun sunsetClouds(): DrawScope.() -> Unit {
    val clouds = path("M-5 760Q52 752 75 804Q120 793 148 836Q214 811 254 842Q277 792 328 807Q353 750 417 760V${sceneBottom}H-5Z")
    return {
        drawPath(clouds, Color(0xffffcdd0))
        translate(top = 42f) { drawPath(clouds, Color(0xffffe4c8)) }
        translate(top = 84f) { drawPath(clouds, Color(0xfffff9ec)) }
    }
}

// Landscapes stretch with the viewport. Cancel that stretch around each celestial body.
private fun DrawScope.roundAt(center: Offset, draw: DrawScope.() -> Unit) {
    val fit = minOf(size.width / sceneWidth, size.height / sceneHeight)
    scale(fit * sceneWidth / size.width, fit * sceneHeight / size.height, center, draw)
}

private fun DrawScope.sun(center: Offset, radius: Float) = roundAt(center) {
    drawCircle(Color(0x18fff9ec), radius + 15f, center)
    drawCircle(Color(0x22fff9ec), radius + 6f, center)
    drawCircle(Color(0xffffedb7), radius, center)
}

private fun glacierLake(): DrawScope.() -> Unit {
    val mountains = path("M-1 916V611L62 521 157 697 245 715 362 563 414 630V916Z")
    val snow = path("M26 573L62 521 98 588 65 563 53 578 48 557ZM327 608L362 563 394 604 367 594 355 606 353 590Z")
    val ridge = path("M-1 916V638L92 699 221 810 343 683 414 653V916Z")
    val lake = path("M-1 ${sceneBottom}V734Q214 780 414 724V${sceneBottom}Z")
    val reflections = path("M11 766H94M316 785H387M43 821H122M291 850H336M5 873H67")
    return {
        sun(Offset(331f, 489f), 35f)
        drawPath(mountains, Color(0xff4088b5))
        drawPath(snow, Color(0xffcef4f7))
        drawPath(ridge, Color(0xff326ba2))
        drawPath(lake, Color(0xff76d7ec))
        drawPath(reflections, Color(0xffdcfff9), style = line(6f))
    }
}

private fun peachCanyon(): DrawScope.() -> Unit {
    val mesas = path("M-1 916V621H58L69 674H99L110 734H287L310 609H329L338 532H390L406 615H414V916Z")
    val cliffs = path("M-1 916V686L75 706 103 823H298L322 705 414 664V916Z")
    val floor = path("M-1 ${sceneBottom}V803Q165 896 414 786V${sceneBottom}Z")
    return {
        sun(Offset(75f, 562f), 48f)
        drawPath(mesas, Color(0xffcd5275))
        drawPath(cliffs, Color(0xff9c406f))
        drawPath(floor, Color(0xff703466))
    }
}

private fun crystalOrbit(): DrawScope.() -> Unit {
    val bands = path("M-36 -23H36M-42 -10H42")
    val ring = path("M-44 -8C-108 4 -43 14 0 14S108 4 44 -8")
    val tips = listOf(560, 646, 665, 751, 770, 789, 875, 808, 741, 741, 674, 607, 607)
    val crystals = tips.map { y -> path("M-44 920L-23 ${y + 52}L0 ${y}L20 ${y + 55}L34 920Z") }
    val facet = path("M-23 52l23 -52 3 76Z")
    val ground = path("M-1 ${sceneBottom}V733Q205 922 414 720V${sceneBottom}Z")
    return {
        roundAt(Offset(325f, 490f)) {
            translate(325f, 490f) {
                rotate(-26f, Offset.Zero) {
                    drawCircle(Color(0xffce9cff), 44f, Offset.Zero)
                    drawPath(bands, Color(0xffad77ef), style = line(7f))
                    drawPath(ring, Color(0xffffe095), style = line(8f))
                }
            }
        }
        crystals.forEachIndexed { i, crystal ->
            translate(left = 6f + i * 35f) {
                drawPath(crystal, if (i % 2 == 0) Color(0xff9367de) else Color(0xff7953c1))
                translate(top = tips[i].toFloat()) { drawPath(facet, Color(0xffe0aaff)) }
            }
        }
        drawPath(ground, Color(0xff553696))
    }
}

private fun auroraPines(): DrawScope.() -> Unit {
    val aurora = path("M-10 190Q66 293 116 235T270 190T430 120L430 320Q344 154 243 256T-10 300Z")
    val hills = path("M-1 916V641Q71 597 179 751T414 578V916Z")
    val pine = path("M0 0L-28 85H-16L-42 148H-27L-60 224H-24V420H24V224H60L27 148H42L16 85H28Z")
    val tops = listOf(500, 591, 596, 687, 692, 697, 788, 793, 808, 737, 666, 681, 610, 539, 554)
    val ground = path("M-1 ${sceneBottom}V732Q196 912 414 721V${sceneBottom}Z")
    return {
        drawPath(aurora, Color(0x339affcd))
        drawPath(hills, Color(0xff2f9996))
        tops.forEachIndexed { i, y ->
            translate(i * 30f, y.toFloat()) {
                drawPath(pine, if (i % 2 == 0) Color(0xff237f83) else Color(0xff19687a))
            }
        }
        drawPath(ground, Color(0xff164c69))
    }
}

private fun midnightCity(): DrawScope.() -> Unit {
    val moon = path("M68 401A51 51 0 1 0 131 469Q58 485 68 401Z")
    val roofs = listOf(540, 593, 646, 699, 678, 731, 784, 763, 816, 809, 728, 721, 714, 633, 626, 619, 612)
    val towers = path("M-1 916V743L32 743V636L53 568L74 636V765H323V670L350 595L377 670V728H414V916Z")
    val lights = path("M43 651V683M62 651V683M340 683V714M360 683V714")
    val ground = path("M-1 ${sceneBottom}V756Q206 921 414 749V${sceneBottom}Z")
    return {
        roundAt(Offset(84f, 450f)) { drawPath(moon, Color(0xffffe39a)) }
        roofs.forEachIndexed { i, y ->
            translate(i * 26f, y.toFloat()) {
                drawRoundRect(Color(0xff443781), Offset.Zero, Size(29f, 370f), CornerRadius(2f))
                repeat(5) { row ->
                    val light = if (row % 2 == 0) Color(0xffffcf85) else Color(0xff8674d7)
                    drawRoundRect(light, Offset(6f, 10f + row * 18f), Size(6f, 9f), CornerRadius(1f))
                }
            }
        }
        drawPath(towers, Color(0xff28245d))
        drawPath(lights, Color(0xffffce86), style = line(6f))
        drawPath(ground, Color(0xff211943))
    }
}
