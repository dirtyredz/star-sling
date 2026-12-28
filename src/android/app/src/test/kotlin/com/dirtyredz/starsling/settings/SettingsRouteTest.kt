package com.dirtyredz.starsling.settings

import com.dirtyredz.starsling.gameplay.play.audio.*
import com.dirtyredz.starsling.gameplay.game.RunEngine
import com.dirtyredz.starsling.gameplay.play.*
import com.dirtyredz.starsling.session.Screen
import org.junit.Assert.*
import org.junit.Test

class SettingsRouteTest {
    @Test fun accountsAreOnlyRoutableOnConnectedPhones() {
        val account = SettingsRoute.Account
        assertEquals(account, account.forWindow(false, true))
        assertEquals(SettingsRoute.Settings, account.forWindow(true, true))
        assertEquals(SettingsRoute.Settings, account.forWindow(false, false))
        assertEquals(SettingsRoute.Settings, account.back())
        assertFalse(account.canInstall(Screen.Results))
    }

    @Test fun backStepsThroughTheGuideUnlessTheBoardOwnsBack() {
        val settings = SettingsRoute.Closed.open()
        assertEquals(SettingsRoute.Settings, settings)
        assertEquals(settings, settings.open())
        val guide = SettingsRoute.HowToPlay
        assertEquals(guide, guide.open())
        assertEquals(settings, guide.back())
        assertEquals(SettingsRoute.Closed, settings.back())
        for (route in SettingsRoute.entries) {
            assertEquals(BackTarget.Board, route.systemBack(true))
            assertEquals(if (route.covered) BackTarget.Settings else BackTarget.Game, route.systemBack(false))
        }
    }

    @Test fun pictureSaveStartingPlayUnderEitherPageRequiresResume() {
        assertFalse(SettingsRoute.Closed.covered)
        for (page in listOf(SettingsRoute.Settings, SettingsRoute.HowToPlay)) {
            assertTrue(page.covered)
            assertFalse(page.canInstall(Screen.Saving))
            assertFalse(page.canInstall(Screen.Playing))
            assertEquals(page == SettingsRoute.Settings, page.canInstall(Screen.Results))
        }
    }

    @Test fun firstFrameAfterLongVisitKeepsAimAndFlightSilentAndUnchanged() {
        for (flight in listOf(false, true)) {
            val run = RunEngine()
            run.frame(0)
            if (flight) run.fire(0.0, 1)
            run.frame(500_000_000)
            fun snapshot() = listOf(run.angle, run.tip, run.score, run.durationMs)
            val before = snapshot()
            val heard = Heard(run)
            run.pause()
            run.frame(180_500_000_000)
            assertEquals(before, snapshot())
            assertTrue(runCues(heard, Heard(run)).isEmpty())
            run.frame(180_516_000_000)
            assertEquals(516L, run.durationMs)
        }
    }
}
