package com.dirtyredz.starsling.gameplay.play

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.MainActivity
import com.dirtyredz.starsling.gameplay.game.Stage
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.Screen

class ShotDriver(private val ui: ComposeTestRule) {
    private lateinit var model: GameViewModel
    private lateinit var scenario: ActivityScenario<MainActivity>
    private val clock get() = ui.mainClock

    private data class Frame(
        val level: Int, val stage: Stage, val angle: Double, val pops: Int, val total: Int
    )

    private fun frame() = ui.runOnUiThread {
        with(model.run) { Frame(level, stage, angle, popped, score) }
    }

    fun launch(actions: ShotDriver.() -> Unit) {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        check(target.packageName == "com.dirtyredz.starsling.debug" && BuildConfig.SCORE_BASE.isBlank())
        ActivityScenario.launch(MainActivity::class.java).use { launched ->
            scenario = launched
            scenario.onActivity { model = ViewModelProvider(it)[GameViewModel::class.java] }
            try {
                ui.waitUntil(10_000) { ui.runOnUiThread { model.screen == Screen.Names } }
                ui.waitForIdle()
                actions()
            } catch (failure: Throwable) {
                throw AssertionError("Last state: " + frame(), failure)
            } finally {
                clock.autoAdvance = true
            }
        }
    }

    fun selectNewPlayer(name: String) {
        if (ui.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isEmpty()) {
            // A phone with a player offers no name entry, so another one is written straight to storage.
            ui.runOnUiThread {
                val player = requireNotNull(PlayerName.parse(name))
                model.choosePicture(player, model.picture(player), playNow = true)
            }
        } else {
            ui.onNode(hasSetTextAction()).performTextInput(name)
            ui.onNodeWithText("Pick a picture").performScrollTo().performClick()
            ui.onNodeWithText("Let\u2019s play").performScrollTo().assertIsEnabled().performClick()
        }
        ui.waitUntil(10_000) { ui.runOnUiThread { model.screen == Screen.Hub } }
    }

    /** The phone home offers only its primary player, and it has no control to change who that is. */
    fun makePrimary(name: String) = ui.runOnUiThread {
        model.board.phoneSettings.select(model.board.state.preferenceSuffix, requireNotNull(PlayerName.parse(name)))
    }

    private fun startTurn() {
        val play = ui.onNodeWithText("Play").performScrollTo().assertIsEnabled()
        clock.autoAdvance = false
        play.performClick()
    }

    fun finishMiss(name: String) = launch {
        selectNewPlayer(name)
        playMiss()
    }

    /** From the hub, plays one scoreless turn through to results. */
    fun playMiss() {
        startTurn()
        missTurn(1)
        check(frame().total == 0)
    }

    fun missTurn(level: Int) {
        shoot(level, -28.0..-20.0)
        clock.autoAdvance = true
        ui.waitUntil(10_000) { ui.runOnUiThread { model.screen == Screen.Results } }
    }

    fun systemBack() {
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
    }

    fun earnBest(name: String): Long {
        var duration = 0L
        launch {
            selectNewPlayer(name)
            startTurn()
            for (level in 1..2) {
                shoot(level, -0.5..0.5)
                assertStart(level + 1, level * 30)
            }
            shoot(3, 7.0..8.0)
            val end = frame()
            check(end.stage == Stage.Finished && end.level == 3 && end.pops == 1 && end.total == 61)
            duration = ui.runOnUiThread { model.run.durationMs }
            clock.autoAdvance = true
            ui.waitUntil(10_000) { ui.runOnUiThread { model.screen == Screen.Results } }
            ui.onNodeWithText("Game complete!").assertIsDisplayed()
            ui.onNodeWithText("\u2605 61 \u2605").assertIsDisplayed()
            ui.onNodeWithText("Your best    61").performScrollTo().assertIsDisplayed()
        }
        return duration
    }

    fun assertStart(level: Int, total: Int) {
        clock.advanceTimeBy(48)
        ui.waitForIdle()
        val start = frame()
        check(start.stage == Stage.Aim && start.level == level && start.pops == 0 && start.total == total)
        ui.onNodeWithText("Level $level").assertIsDisplayed()
        ui.onNodeWithText("0/30").assertIsDisplayed()
        ui.onNodeWithText(total.toString()).assertIsDisplayed()
    }

    private fun shoot(level: Int, target: ClosedFloatingPointRange<Double>) {
        repeat(180) {
            clock.advanceTimeByFrame()
            val aim = frame()
            if (aim.level == level && aim.stage == Stage.Aim && aim.angle in target) {
                // PlayScreen latches the angle during Android draw, after the frame callback.
                ui.waitForIdle()
                ui.onRoot().performTouchInput { click(center) }
                val flight = frame()
                check(flight.stage == Stage.Flight && flight.level == level && flight.angle == aim.angle)
                repeat(60) {
                    clock.advanceTimeBy(160)
                    if (frame().stage != Stage.Flight) return
                }
                error("Arrow did not exit")
            }
        }
        error("No aim in $target on level $level")
    }
}
