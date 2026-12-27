package com.dirtyredz.starsling.accounts

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test

class CoalescedJobTest {
    @Test fun requestsDuringARunShareOneRerun() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        var runs = 0
        val job = CoalescedJob(this) {
            runs++
            gate.await()
        }
        job.request()
        yield()
        repeat(5) { job.request() }
        assertEquals(1, runs)
        gate.complete(Unit)
        repeat(3) { yield() }
        assertEquals(2, runs)
        job.request()
        yield()
        assertEquals(3, runs)
    }
}
