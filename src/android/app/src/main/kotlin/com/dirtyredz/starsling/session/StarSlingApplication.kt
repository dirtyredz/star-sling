package com.dirtyredz.starsling.session

import android.app.Application
import kotlinx.coroutines.MainScope

class StarSlingApplication : Application() {
    val board by lazy { SharingSession(this, MainScope()) }

    /** Levels picked on the level picker, kept until the process ends. */
    internal val chosenLevels = mutableMapOf<String, Int>()
}
