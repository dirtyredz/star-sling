package com.dirtyredz.starsling.session

import android.app.Application
import kotlinx.coroutines.MainScope

class StarSlingApplication : Application() {
    val board by lazy { SharingSession(this, MainScope()) }
}
