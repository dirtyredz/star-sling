package com.dirtyredz.starsling.session

import android.app.Application
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.accounts.AccountServices
import com.dirtyredz.starsling.settings.update.ReleaseUpdater
import com.dirtyredz.starsling.settings.update.UpdateFlow
import kotlinx.coroutines.MainScope

class StarSlingApplication : Application() {
    val board by lazy { SharingSession(this, MainScope()) }
    internal val updates by lazy {
        val updater = ReleaseUpdater(this)
        UpdateFlow(MainScope(), updater::check, updater::download)
    }
    internal val accounts by lazy { AccountServices(this, BuildConfig.SCORE_BASE, board.installation, board.consent, chosenLevels, board::refresh) }

    /** Levels picked on the level picker, kept until the process ends. */
    internal val chosenLevels = mutableMapOf<String, Int>()
}
