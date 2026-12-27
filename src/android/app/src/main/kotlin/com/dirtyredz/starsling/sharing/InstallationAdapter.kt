package com.dirtyredz.starsling.sharing

import com.dirtyredz.gameservices.sharing.InstallationStorage
import com.dirtyredz.gameservices.sharing.credential
import com.dirtyredz.starsling.scores.UnknownToken

/** Lends Family's saved token to the shared library, so accounts never register a second one. */
class InstallationAdapter(private val store: BoardStore) : InstallationStorage {
    override val token get() = store.token
    override fun register(value: String) = store.register(value)

    /** Runs [call] with a token in the store, replacing it once if the Worker no longer knows it. */
    fun <T> registered(issue: () -> String, call: () -> T): T {
        val token = credential(issue = issue)
        return try {
            call()
        } catch (_: UnknownToken) {
            credential(token, issue)
            call()
        }
    }
}
