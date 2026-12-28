package com.dirtyredz.starsling.session

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.gameplay.play.ShotDriver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class PerfectRunTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test
    fun twoClearsThenOnePopEndsTheRun() {
        ShotDriver(ui).earnBest("Iris")
    }
}
