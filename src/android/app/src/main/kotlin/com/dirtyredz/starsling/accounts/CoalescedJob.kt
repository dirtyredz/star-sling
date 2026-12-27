package com.dirtyredz.starsling.accounts

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** One run at a time; requests made during a run share a single rerun. Main thread only. */
internal class CoalescedJob(private val scope: CoroutineScope, private val work: suspend () -> Unit) {
    private var job: Job? = null
    private var again = false

    fun request() {
        if (job?.isActive == true) {
            again = true
            return
        }
        job = scope.launch {
            do {
                again = false
                work()
            } while (again)
        }
    }
}
