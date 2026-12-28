package com.dirtyredz.starsling.settings.update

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
    private val tag = "v99.0.0"
    private val file by lazy { cache.newFile() }
    private fun offered(download: suspend (String, (Transfer) -> Unit) -> File = { _, _ -> file }) =
        UpdateFlow(scope, { tag }, download).apply {
            check()
            assertEquals(Offered(tag), state)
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
        flow.download()
        flow.download()
        flow.check()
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
        flow.download()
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
        flow.close()
        flow.check()
        flow.permissionReturned(recreated, true)
        assertEquals(1, recreated.launches)
        assertEquals(Offered(tag), flow.state)
    }

    @Test fun launchFailureRetainsFileButEvictionRequiresCheck() {
        val host = Host(true).apply { fail = true }
        val flow = offered()
        flow.download()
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
        flow.download()
        assertEquals(Offered(tag, retry = true), flow.state)
        flow.download()
        assertTrue(flow.state is Idle)
        flow.download()
        assertEquals(2, attempts)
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
        flow.download()
        flow.close()
        assertTrue(cancelled)
        assertEquals(Idle(), flow.state)
    }
}
