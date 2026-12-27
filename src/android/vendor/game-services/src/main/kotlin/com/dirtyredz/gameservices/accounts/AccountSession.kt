package com.dirtyredz.gameservices.accounts

import com.dirtyredz.gameservices.world.WorldClient
import java.io.IOException
import java.util.UUID

class Restored internal constructor(val session: AccountSession, val profiles: List<Profile>)
data class Device(val id: String, val game: String, val authenticated: Long, val lastSeen: Long, val signedIn: Boolean)
data class Devices(val current: String, val devices: List<Device>)

class AccountSession internal constructor(
    private val client: AccountClient,
    val account: String,
    private val id: String
) {
    private suspend fun <T> use(block: AccountClient.Operation.() -> T) = client.useSession(id, block)

    val world = WorldClient(client, id)

    suspend fun refresh() = use { this.refresh() }

    suspend fun restore(): List<Profile> = use {
        call("profiles", null).rows("profiles").map { it.profile() }
    }

    suspend fun preview(player: PlayerSave, profile: String? = null): Preview = use {
        val body = player.fields(client.game, child).toMutableMap()
        if (profile != null) body["profile"] = profile
        val result = call("profiles/preview", body)
        Preview(
            result["current"]?.fields()?.profile(),
            result.number("best").toInt(),
            result.number("progress"),
            result.getValue("pictureConflict") as Boolean
        )
    }

    suspend fun attach(localId: String, player: PlayerSave) = queue(localId, player, null)
    suspend fun save(localId: String, player: PlayerSave, current: Profile) = queue(localId, player, current)

    private suspend fun queue(localId: String, player: PlayerSave, current: Profile?): Pending = use {
        require(localId.isNotBlank())
        val old = saves[localId]?.fields() ?: emptyMap()
        check("pending" !in old)
        val receipt = old["receipt"]?.fields()
        check(receipt == null || receipt.string("profile") == current?.id)
        val body = player.fields(client.game, child).toMutableMap()
        if (current != null) {
            body["profile"] = current.id
            body["revision"] = current.revision
        }
        body["operation"] = UUID.randomUUID().toString()
        body.requestBytes()
        updateSaves(saves + (localId to (old + ("pending" to body))))
        body.pending(localId)
    }

    suspend fun status(): List<SaveStatus> = use {
        saves.map { (localId, raw) ->
            val entry = raw.fields()
            SaveStatus(localId, entry["pending"]?.fields()?.pending(localId), entry["receipt"]?.fields()?.receipt())
        }
    }

    suspend fun sync(pending: Pending): Receipt = use {
        val entry = saves[pending.localId].fields()
        val body = entry["pending"].fields()
        check(body["operation"] == pending.operation)
        if (child && "name" in body) throw AccountUnavailable()
        val profile = body["profile"]
        val ack = call(if (profile == null) "profiles/attach" else "saves", body)
        val receipt = ack.receipt()
        if (receipt.operation != pending.operation || (profile != null && profile != receipt.profile) ||
            receipt.revision != (if (profile == null) 1L else body.number("revision") + 1) ||
            receipt.saved <= 0
        ) {
            throw IOException("Unmatched save receipt")
        }
        updateSaves(saves + (pending.localId to mapOf("receipt" to ack)))
        receipt
    }

    suspend fun discard(pending: Pending) = use {
        val entry = saves[pending.localId].fields()
        check(entry["pending"].fields()["operation"] == pending.operation)
        updateSaves(
            if ("receipt" in entry) {
                saves + (pending.localId to (entry - "pending"))
            } else {
                saves - pending.localId
            }
        )
    }

    suspend fun publish(profile: String) = use {
        if (child || client.game != "star-sling") throw AccountUnavailable()
        check(call("profiles/publish", mapOf("profile" to profile))["published"] == true)
    }

    suspend fun devices(): Devices = use {
        val result = call("accounts/devices", null)
        Devices(
            result.string("current"),
            result.rows("devices").map {
                Device(
                    it.string("id"),
                    it.string("game"),
                    it.number("authenticated"),
                    it.number("lastSeen"),
                    it.number("signedIn") == 1L
                )
            }
        )
    }

    suspend fun revoke(deviceId: String) = use {
        check(call("accounts/revoke", mapOf("id" to deviceId), deviceId == id)["revoked"] == true)
    }

    suspend fun signOut() = use {
        check(call("auth/sign-out", endsSession = true)["signedOut"] == true)
    }

    suspend fun signOutEverywhere() = use {
        check(call("accounts/sign-out-everywhere", endsSession = true)["signedOut"] == true)
    }

    suspend fun replacementKey(): Challenge = use {
        val result = call("accounts/key")
        Challenge(result.string("key"), result.number("expires"))
    }

    suspend fun confirmReplacementSaved(key: String) = use {
        check(call("accounts/rotate", mapOf("key" to key, "saved" to true), true)["rotated"] == true)
    }

    suspend fun deleteProfile(profile: String) = erase("profiles/delete", "profile", profile)
    suspend fun removeGame() = erase("accounts/remove-game", "game")
    suspend fun deleteAccount() = erase("accounts/delete", "account")

    private suspend fun erase(path: String, scope: String, profile: String? = null) = use {
        val body = mutableMapOf("confirm" to scope)
        if (profile != null) body["profile"] = profile
        check(call(path, body, true)["deleted"] == scope)
        updateSaves(
            if (profile == null) {
                emptyMap()
            } else {
                saves.filterValues {
                    val entry = it.fields()
                    entry["receipt"]?.fields()?.get("profile") != profile &&
                        entry["pending"]?.fields()?.get("profile") != profile
                }
            }
        )
    }
}
