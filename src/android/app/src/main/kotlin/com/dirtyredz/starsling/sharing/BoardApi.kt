package com.dirtyredz.starsling.sharing

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.scores.*
import org.json.JSONObject
import java.io.IOException

const val termsVersion = 1

data class Membership(val board: Long?, val terms: Int = 0,
    val required: Int = termsVersion, val sharingEnabled: Boolean = false) {
    val accepted get() = terms == termsVersion && required == termsVersion
}

enum class Reason(val label: String, val wire: String) {
    Rude("Rude name", "rude_name"), Personal("Personal info", "personal_info"),
    Bullying("Bullying", "bullying"), Impersonation("Impersonation", "impersonation")
}

class Invitation(val code: String, val expires: Long)
class SharingClosed : IOException()
class UpdateRequired : IOException()

internal fun admit(current: () -> Membership, submit: () -> Membership): Membership {
    val before = current()
    if (before.board != null) return before
    if (before.required != termsVersion) throw UpdateRequired()
    if (!before.sharingEnabled) throw SharingClosed()
    return try {
        submit()
    } catch (failure: Exception) {
        current().takeIf { it.board != null } ?: throw failure
    }
}

/** Create, invite and join answer 403 while sharing is off. That is not a revoked device. */
internal fun <T> gated(expected: Long?, current: () -> Membership, sharingRequired: Boolean = true, post: () -> T): T = try {
    post()
} catch (_: DeviceRevoked) {
    val member = current()
    if (expected != null && member.board != expected) throw DeviceRevoked()
    if (sharingRequired && !member.sharingEnabled) throw SharingClosed()
    throw ScoreRejected(403)
}

class BoardApi(private val http: WorkerTransport, private val token: String, private val expected: Long?) {
    private val path = "/v2/board"
    private fun terms() = JSONObject().put("termsVersion", termsVersion)

    private fun JSONObject.membership() = Membership(
        if (get("board") == JSONObject.NULL) null else getLong("board").also { require(it >= 0) },
        getInt("termsVersion"), optInt("requiredTermsVersion", termsVersion),
        optBoolean("sharingEnabled")
    )

    fun current() = http.request(path, token).membership()

    fun verify() = current().also {
        if (it.board != expected) throw DeviceRevoked()
    }

    private fun memberRequest(send: () -> JSONObject) = gated(expected, ::current, false, send)

    fun checkCode(code: String) {
        val reply = gated(expected, ::current) {
            http.request("$path/check", token, "POST", JSONObject().put("code", code))
        }
        if (reply.getInt("requiredTermsVersion") != termsVersion) throw UpdateRequired()
    }

    fun enter(code: String) = admit(::current) {
        gated(expected, ::current) {
            http.request("$path/join", token, "POST", terms().put("code", code)).membership()
        }
    }

    fun accept() {
        check(memberRequest { http.request("/v2/terms", token, "POST", terms()) }.getInt("termsVersion") == termsVersion)
    }

    fun invite(): Invitation {
        val response = gated(expected, ::current) { http.request("$path/invite", token, "POST") }
        return Invitation(response.getString("code"), response.getLong("expires"))
    }

    fun leave() {
        verify()
        check(memberRequest { http.request(path, token, "DELETE") }.get("board") == JSONObject.NULL)
    }

    fun report(name: PlayerName, reason: Reason) {
        val body = JSONObject().put("name", name.display).put("reason", reason.wire)
        check(memberRequest { http.request("$path/report", token, "POST", body) }.getBoolean("reported"))
    }

    fun addPlayer(name: PlayerName) {
        val body = JSONObject().put("name", name.display)
        check(memberRequest { http.request("$path/name", token, "POST", body) }.getBoolean("added"))
    }

    fun remove(name: PlayerName) {
        val body = JSONObject().put("name", name.display)
        check(memberRequest { http.request("$path/remove", token, "POST", body) }.getBoolean("removed"))
    }
}
