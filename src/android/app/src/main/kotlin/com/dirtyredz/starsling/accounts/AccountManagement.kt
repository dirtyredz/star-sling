package com.dirtyredz.starsling.accounts

import com.dirtyredz.gameservices.accounts.AccountSession
import com.dirtyredz.gameservices.accounts.Devices

internal sealed interface Change {
    object Here : Change
    object Everywhere : Change
    data class Revoke(val id: String, val label: String) : Change
    class Rotate(val ticket: Ticket) : Change
    data class Player(val id: String, val label: String) : Change
    object AllPlayers : Change
    object Account : Change
}

internal interface Management {
    val account: String
    suspend fun devices(): Devices
    suspend fun replacement(): Ticket
    suspend fun signOut()
    suspend fun signOutEverywhere()
    suspend fun revoke(id: String)
    suspend fun rotate(key: String)
    suspend fun deletePlayer(id: String)
    suspend fun deletePlayers()
    suspend fun deleteAccount()
    suspend fun clear(profile: String?)
}

internal class SessionManagement(
    private val session: AccountSession,
    private val saves: PlayerSaves
) : Management {
    override val account = session.account
    override suspend fun devices() = session.devices()
    override suspend fun replacement() = session.replacementKey().let { Ticket(it.value, it.expires) }
    override suspend fun signOut() = session.signOut()
    override suspend fun signOutEverywhere() = session.signOutEverywhere()
    override suspend fun revoke(id: String) = session.revoke(id)
    override suspend fun rotate(key: String) = session.confirmReplacementSaved(key)
    override suspend fun deletePlayer(id: String) = session.deleteProfile(id)
    override suspend fun deletePlayers() = session.removeGame()
    override suspend fun deleteAccount() = session.deleteAccount()
    override suspend fun clear(profile: String?) = saves.clear(account, profile)
}

internal suspend fun Management.applyConfirmed(change: Change) {
    when (change) {
        Change.Here -> signOut()
        Change.Everywhere -> signOutEverywhere()
        is Change.Revoke -> revoke(change.id)
        is Change.Rotate -> rotate(change.ticket.value)
        is Change.Player -> {
            deletePlayer(change.id)
            clear(change.id)
        }
        Change.AllPlayers -> {
            deletePlayers()
            clear(null)
        }
        Change.Account -> {
            deleteAccount()
            clear(null)
        }
    }
}
