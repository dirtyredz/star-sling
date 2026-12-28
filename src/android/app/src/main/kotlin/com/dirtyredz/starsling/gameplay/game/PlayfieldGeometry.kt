package com.dirtyredz.starsling.gameplay.game

import kotlin.math.*

class PlayfieldGeometry(private val view: View, run: RunEngine) {
    /** Canvas size, plus how far the screen extends beyond its sides and top. */
    class View(val width: Float, val height: Float, val marginX: Float, val marginY: Float)

    val scale = min(view.width / 380f, view.height / 800f)
    val pivotX = view.width / 2
    val pivotY = view.height / 2 + max(310f, run.cameraTip * cos(Math.toRadians(run.angle)).toFloat()) * scale
    val stackTop = -view.marginY

    fun shouldDrawBalloon(index: Int): Boolean {
        val center = pivotY - Difficulty.distance(index) * scale
        // Include bursts whose centers have scrolled past either edge.
        val margin = 110f * scale
        return center in (stackTop - margin)..(view.height + margin)
    }

    /** True once the whole arrow is past the top or a side of the screen. */
    fun cleared(tip: Float, angle: Double): Boolean {
        val radians = Math.toRadians(angle)
        val tail = (tip - arrowLength) * scale
        val x = pivotX + tail * sin(radians).toFloat()
        val y = pivotY - tail * cos(radians).toFloat()
        val pastTop = y < -view.marginY
        // A wide miss leaves by a side before it can reach the top.
        val pastSide = x < -view.marginX || x > view.width + view.marginX
        return pastTop || pastSide
    }

    companion object {
        const val arrowLength = 103f
    }
}
