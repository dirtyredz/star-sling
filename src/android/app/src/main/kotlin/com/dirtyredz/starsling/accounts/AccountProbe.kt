package com.dirtyredz.starsling.accounts

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The service answers its recovery help page only while accounts are on.
 * No token or player data is sent, and nothing at all while online access is off.
 */
internal class AccountProbe(private val base: String, private val status: (String) -> Int = ::pageStatus) {
    suspend fun available(online: Boolean): Boolean {
        if (!online || base.isBlank()) return false
        return withContext(Dispatchers.IO) {
            try {
                status("$base/recovery-help") == 200
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
        }
    }
}

/** A signed-in phone is deliberately no exception: only the live answer shows the entry. */
internal fun showAccountEntry(boardMode: Boolean, recoveryHelpOk: Boolean) = !boardMode && recoveryHelpOk

private fun pageStatus(address: String): Int {
    val connection = URL(address).openConnection() as HttpURLConnection
    return try {
        connection.instanceFollowRedirects = false
        connection.useCaches = false
        connection.connectTimeout = 3000
        connection.readTimeout = 3000
        connection.responseCode
    } finally {
        connection.disconnect()
    }
}
