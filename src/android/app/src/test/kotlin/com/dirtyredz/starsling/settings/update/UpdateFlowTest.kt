package com.dirtyredz.starsling.settings.update

import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.settings.SettingsRoute
import java.io.File
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateFlowTest {
    @get:Rule val cache = TemporaryFolder()
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    private val window = Any()
    private val tag = "v99.0.0"
    private val file by lazy { cache.newFile() }
    private fun offered(download: suspend (String, (Transfer) -> Unit) -> File = { _, _ -> file }) =
        UpdateFlow(scope, { tag }, download).apply {
            check(window)
            assertEquals(Offered(tag), state)
        }

    @Test fun onlyIdleOffersAnotherUpdateCheck() {
        assertTrue(Idle().showCheck)
        assertTrue(Idle("No update available").showCheck)
        val ready = Ready(file)
        for (state in listOf(Checking, Offered(tag), Offered(tag, retry = true), Downloading(),
            Verifying, ready, Permission(ready), Installing(ready))) {
            assertFalse(state.toString(), state.showCheck)
        }
    }

    private class Host(var granted: Boolean) : Installer {
        var requests = 0
        var launches = 0
        var fail = false
        override fun allowed() = granted
        override fun requestPermission() { requests++ }
        override fun install(file: File) {
            if (fail) throw IOException()
            launches++
        }
    }

    @Test fun destroyedPhoneReturnsToTheSameTransferAndPendingInstall() {
        val stream = CompletableDeferred<Unit>()
        var downloads = 0
        var verifications = 0
        val flow = offered { _, report ->
            downloads++
            report(Downloading(1, 3))
            stream.await()
            report(Verifying)
            verifications++
            file
        }
        fun recreated() = flow.restoreSettings(SettingsRoute.Closed, Screen.Names)
        flow.download(window)
        assertEquals(SettingsRoute.Settings, recreated())
        assertEquals(Downloading(1, 3), flow.state)
        stream.complete(Unit)
        val first = Host(false)
        assertEquals(SettingsRoute.Settings, recreated())
        flow.permissionReturned(first, true)
        assertEquals(0, first.requests)
        assertEquals(Ready(file), flow.state)
        flow.install(first)
        assertEquals(1, first.requests)

        val next = Host(true)
        val restored = recreated()
        assertEquals(SettingsRoute.Settings, restored)
        repeat(2) { flow.permissionReturned(next, restored.canInstall(Screen.Names)) }
        assertEquals(1, downloads)
        assertEquals(1, verifications)
        assertEquals(1, next.launches)
        flow.installerReturned()
        flow.close(window)
        assertEquals(SettingsRoute.Closed, recreated())
    }

    @Test fun recreationPreservesHiddenRoutesAndDoesNotInterruptPlayOrSaving() {
        val flow = offered()
        flow.download(window)
        for (screen in listOf(Screen.Playing, Screen.Saving)) {
            assertEquals(SettingsRoute.Closed, flow.restoreSettings(SettingsRoute.Closed, screen))
        }
        assertEquals(SettingsRoute.HowToPlay, flow.restoreSettings(SettingsRoute.HowToPlay, Screen.Names))
    }

    @Test fun onlyOneDownloadAndOneExplicitLaunch() {
        val stream = CompletableDeferred<Unit>()
        val verification = CompletableDeferred<Unit>()
        val host = Host(true)
        var downloads = 0
        val flow = offered { _, report ->
            downloads++
            report(Downloading(1, 3))
            stream.await()
            report(Verifying)
            verification.await()
            file
        }
        flow.install(host)
        flow.download(window)
        flow.download(window)
        flow.check(window)
        assertEquals(Downloading(1, 3), flow.state)
        flow.install(host)
        stream.complete(Unit)
        assertEquals(Verifying, flow.state)
        flow.install(host)
        verification.complete(Unit)
        assertEquals(Ready(file), flow.state)
        flow.permissionReturned(host, true)
        assertEquals(0, host.launches)
        repeat(2) { flow.install(host) }
        assertEquals(1, downloads)
        assertEquals(1, host.launches)
        flow.installerReturned()
        flow.permissionReturned(host, true)
        assertEquals(Ready(file), flow.state)
        assertEquals(1, host.launches)
    }

    @Test fun permissionReturnUsesNewHostOnlyOnceAndRequiresVisibleSettings() {
        val flow = offered()
        val host = Host(false)
        flow.download(window)
        repeat(2) { flow.install(host) }
        assertEquals(1, host.requests)
        flow.permissionReturned(host, true)
        assertTrue(flow.state is Ready)
        assertEquals(0, host.launches)
        flow.install(host)
        val recreated = Host(true)
        flow.permissionReturned(recreated, false)
        flow.permissionReturned(recreated, true)
        assertEquals(0, recreated.launches)
        flow.install(host)
        repeat(2) { flow.permissionReturned(recreated, true) }
        assertEquals(1, recreated.launches)
        flow.installerReturned()
        flow.install(host)
        flow.close(window)
        flow.check(window)
        flow.permissionReturned(recreated, true)
        assertEquals(1, recreated.launches)
        assertEquals(Offered(tag), flow.state)
    }

    @Test fun launchFailureRetainsFileButEvictionRequiresCheck() {
        val host = Host(true).apply { fail = true }
        val flow = offered()
        flow.download(window)
        flow.install(host)
        assertTrue(flow.state is Ready)
        assertTrue(file.delete())
        host.fail = false
        flow.install(host)
        assertTrue(flow.state is Idle)
        assertEquals(0, host.launches)
    }

    @Test fun transferCanRetryButRejectionRequiresRecheck() {
        var attempts = 0
        val flow = offered { _, report ->
            if (++attempts == 1) throw IOException()
            report(Verifying)
            throw IllegalArgumentException()
        }
        flow.download(window)
        assertEquals(Offered(tag, retry = true), flow.state)
        flow.download(window)
        assertTrue(flow.state is Idle)
        flow.download(window)
        assertEquals(2, attempts)
    }

    @Test fun onlyTheWindowThatStartedTheUpdateCancelsItWhileThatWindowLives() {
        val second = Any()
        val flow = offered { _, report ->
            report(Downloading(1, 3))
            awaitCancellation()
        }
        flow.download(window)
        flow.close(second)
        assertEquals(Downloading(1, 3), flow.state)
        flow.close(window)
        assertEquals(Idle(), flow.state)

        flow.check(window)
        flow.download(window)
        flow.release(window)
        assertEquals(Downloading(1, 3), flow.state)
        flow.close(second)
        assertEquals(Idle(), flow.state)
    }

    @Test fun closingCancelsPendingDownloadAndDiscardsLateProgress() {
        var cancelled = false
        val flow = offered { _, report ->
            try {
                awaitCancellation()
            } finally {
                cancelled = true
                report(Verifying)
            }
        }
        flow.download(window)
        flow.close(window)
        assertTrue(cancelled)
        assertEquals(Idle(), flow.state)
    }
}
