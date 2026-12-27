package com.dirtyredz.starsling.accounts

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The service answers its recovery help page only while accounts are on.
 * The request carries no token or player data.
 */
internal class AccountProbe(private val base: String, private val status: (String) -> Int = ::pageStatus) {
    suspend fun available(): Boolean {
        if (base.isBlank()) return false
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
