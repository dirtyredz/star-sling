package com.dirtyredz.starsling.gameplay.play

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.dirtyredz.starsling.*

internal enum class StoreScene(override val id: String, private vararg val colors: Long) : SkyScene {
    BeaconBay("background.beacon-bay", 0xff182465, 0xff24519c, 0xff50b5cd, 0xffffb497),
    WindroseHill("background.windrose-hill", 0xff6133a7, 0xffed749e, 0xffffd696),
    TideGates("background.tide-gates", 0xff14387e, 0xff19b9c4, 0xfffff296),
    CometRidge("background.comet-ridge", 0xff21154b, 0xff713fc2, 0xffff8db4);

    override fun gradient() = Brush.verticalGradient(colors.map { Color(it) })

    override fun scenery(viewport: Size) = landscape(StoreFrame(viewport), preview = false)

    fun preview(viewport: Size) = landscape(StoreFrame(viewport, preview = true), preview = true)

    private fun landscape(frame: StoreFrame, preview: Boolean): DrawScope.() -> Unit {
        val draw = when (this) {
            BeaconBay -> beaconBay(frame, preview)
            WindroseHill -> windroseHill(frame)
            TideGates -> tideGates(frame)
            CometRidge -> cometRidge(frame)
        }
        return {
            translate(top = frame.top) { scale(frame.sx, frame.sy, Offset.Zero, draw) }
        }
    }
}

// Play uses a bottom-aligned 200-unit square. Cards crop the same drawing at y=165.
internal class StoreFrame(viewport: Size, preview: Boolean = false) {
    private val height = if (preview) 165f else 200f
    val sx = viewport.width / 200f
    val sy = if (preview) viewport.height / height else minOf(sx, viewport.height / height)
    val top = viewport.height - height * sy
    val bottom = height + viewport.height * skyTravel / sy + 2f
}

private fun DrawScope.sun(frame: StoreFrame, x: Float, y: Float, r: Float) {
    val center = Offset(x, y)
    val fit = minOf(frame.sx, frame.sy)
    scale(fit / frame.sx, fit / frame.sy, center) {
        drawCircle(Color(0x20fff9eb), r * 1.6f, center)
        drawCircle(Color(0x33fff9eb), r * 1.24f, center)
        drawCircle(Color(0xfffff2ae), r, center)
    }
}

private fun sea(bottom: Float): DrawScope.() -> Unit {
    val shore = path("M0 130L32 120L64 129L83 145L134 140L184 125H200V200H0Z")
    val foam = path("M0 143Q42 154 112 143T200 137V200H0Z")
    val swell = path("M0 153Q49 145 98 156T200 149V200H0Z")
    val water = path("M0 165Q61 175 115 162T200 166V${bottom}H0Z")
    val glints = path("M110 149h19m5 -3h14m-117 10h22m87 9h22m-42 9h6m-63 -4h13")
    val stroke = line(2f)
    return {
        drawPath(shore, Color(0xff28558d))
        drawPath(foam, Color(0xff33b7c6))
        drawPath(swell, Color(0xff207bb0))
        drawPath(water, Color(0xff20467c))
        drawPath(glints, Color(0xffaff5ed), style = stroke)
    }
}

private fun beaconBay(frame: StoreFrame, preview: Boolean): DrawScope.() -> Unit {
    val beam = path("M58 78L230 35V92Z")
    val rock = path("M0 133L32 116L76 124L98 146L0 159Z")
    val tower = path("M38 126L46 82H62L69 126Z")
    val stripes = path("M40 113L42 102L65 93L66 104Z M47 82H61V89L44 96Z")
    val roof = path("M41 68L54 58L67 68Z M39 82H69V86H39Z M51 126V116Q54 111 57 116V126Z")
    val birds = path("M95 82q6 -3 10 3q2 -6 8 -6M118 69q5 -2 8 2q2 -4 7 -4M82 68q3 -1 6 2q1 -4 5 -4")
    val waves = sea(frame.bottom)
    return {
        translate(left = if (preview) 0f else -18f) {
            drawPath(beam, Color(0x65fffaab))
            drawPath(rock, Color(0xff364779))
            drawPath(tower, Cream)
            drawPath(stripes, Color(0xfff25459))
            drawRoundRect(Gold, Offset(45f, 69f), Size(18f, 14f), CornerRadius(1f))
            drawRoundRect(Plum, Offset(45f, 69f), Size(18f, 14f), CornerRadius(1f), style = line(3f))
            drawPath(roof, Plum)
            drawCircle(Cream, 5f, Offset(54f, 76f))
        }
        translate(if (preview) 0f else 40f, if (preview) 0f else -22f) {
            drawPath(birds, Color(0xff324479), style = line(2f))
        }
        sun(frame, if (preview) 155f else 164f, 103f, 16f)
        waves()
    }
}

private fun windroseHill(frame: StoreFrame): DrawScope.() -> Unit {
    val hills = path("M0 115Q70 82 200 127V200H0Z")
    val ridge = path("M0 135Q100 153 200 100V200H0Z")
    val meadow = path("M0 124Q87 137 200 170V${frame.bottom}H0Z")
    val tower = path("M-14 50L-7 0H7L14 50Z")
    val roof = path("M-11 -1L0 -13L11 -1Z M-3 48V35H3V48Z")
    val sail = path("M0 0V-34H7V-12H0")
    val edge = line(1.6f)
    fun DrawScope.mill(x: Float, y: Float, factor: Float) = translate(x, y) {
        scale(factor, Offset.Zero) {
            drawPath(tower, Cream)
            drawPath(roof, Plum)
            repeat(4) {
                rotate(25f + 90f * it, Offset.Zero) {
                    drawPath(sail, Color(0xffffdc89))
                    drawPath(sail, Plum, style = edge)
                }
            }
            drawCircle(Plum, 5f, Offset.Zero)
            drawCircle(Gold, 3f, Offset.Zero)
        }
    }
    return {
        sun(frame, 64f, 94f, 32f)
        drawPath(hills, Color(0xffbd5587))
        mill(42f, 93f, .65f)
        mill(127f, 77f, 1.17f)
        drawPath(ridge, Color(0xff773a86))
        drawPath(meadow, Color(0xff442665))
        repeat(30) {
            val x = (it * 17 % 200).toFloat()
            drawCircle(Color(0xffffbe77), 1f + it % 3, Offset(x, 140f + it * 31 % 50 + x * .18f))
        }
    }
}

private fun tideGates(frame: StoreFrame): DrawScope.() -> Unit {
    val peaks = path("M0 110L33 68L80 128L160 80L200 134V200H0Z")
    val arch = path("M-5 150V51L20 43L34 65L59 70L71 84L85 145H62Q42 64 24 151Z M144 150L160 80L178 69L200 45V154Z")
    val grass = path("M0 51L20 39L37 61L60 66L72 82L44 75L22 58L0 65Z M155 92L162 73L178 64L200 34V61Z")
    val waves = sea(frame.bottom)
    return {
        sun(frame, 109f, 82f, 21f)
        drawPath(peaks, Color(0xff2485a5))
        drawPath(arch, Color(0xff174774))
        drawPath(grass, Color(0xff79de83))
        waves()
    }
}

private fun cometRidge(frame: StoreFrame): DrawScope.() -> Unit {
    val comet = path("M80 64L166 18L96 60Z")
    val peaks = path("M0 119L45 88L79 106L166 87L200 121V200H0Z")
    val dome = path("M92 133V98A34 34 0 0 1 160 98V133Z")
    val shadow = path("M124 64Q149 78 143 100H160Q160 67 124 64")
    val scope = path("M87 99H165M115 79L88 53")
    val lens = path("M85 58L93 48")
    val ridge = path("M0 156L68 119H173L200 112V${frame.bottom}H0Z")
    return {
        sun(frame, 48f, 56f, 15f)
        drawPath(comet, Color(0xaafff8ed))
        drawPath(peaks, Color(0xff7145a1))
        drawPath(dome, Color(0xffe2b5fc))
        drawPath(shadow, Color(0xffa974dd))
        drawPath(scope, Plum, style = line(9f))
        drawPath(lens, Gold, style = line(5f))
        drawPath(ridge, Color(0xff30205e))
        repeat(5) { drawRoundRect(Gold, Offset(99f + it * 12, 106f), Size(6f, 9f), CornerRadius(2f)) }
    }
}
