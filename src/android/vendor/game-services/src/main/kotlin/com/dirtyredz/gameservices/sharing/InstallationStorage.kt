package com.dirtyredz.gameservices.sharing

/** Persists the one Worker bearer of an installation, shared by Family, account and World calls. */
interface InstallationStorage {
    val token: String?
    fun register(value: String)
}

private val registration = Any()

/**
 * Reads, registers and persists as one step across every client in the process.
 * [rejected] replaces a bearer the Worker no longer knows.
 */
fun InstallationStorage.credential(rejected: String? = null, issue: () -> String): String = synchronized(registration) {
    token?.takeIf { it != rejected } ?: issue().also(::register)
}
