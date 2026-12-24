package com.dirtyredz.starsling.game

import kotlin.math.min

class PlayfieldGeometry(width: Float, height: Float) {
    val scale = min(width / 380f, height / 800f)
    val pivotX = width / 2
    val pivotY = height / 2 + 310f * scale
}
