package com.dirtyredz.starsling.game

import kotlin.math.*

class PlayfieldGeometry(width: Float, height: Float, run: RunEngine) {
    private val radians = Math.toRadians(run.angle)
    private val x = run.tip * sin(radians).toFloat()
    private val y = run.tip * cos(radians).toFloat()
    // Widen the view on stray shots so the arrow and stack stay together.
    val scale = min(width / max(380f, abs(x) + 180f), height / 800f)
    val pivotX = width / 2 - (x - x.coerceIn(-80f, 80f)) * scale / 2
    val pivotY = height / 2 + max(310f, y) * scale
}
