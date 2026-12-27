package com.dirtyredz.gameservices.accounts

import android.content.Context
import com.dirtyredz.gameservices.GameServicesConfig
import com.dirtyredz.gameservices.sharing.DeviceAge
import com.dirtyredz.gameservices.sharing.InstallationStorage
import com.dirtyredz.gameservices.sharing.credential
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class Consent(val age: DeviceAge?, val saves: Boolean, val world: Boolean = false) {
    internal fun fields(): Fields {
        val enabled = age != null && saves
        val band = when (age) {
            null -> "unknown"
            DeviceAge.Under13 -> "under13"
            DeviceAge.Teen -> "13-17"
            DeviceAge.Adult -> "18+"
        }
        return mapOf(
            "age" to band,
            "policy" to 1,
            "saves" to enabled,
            "world" to (enabled && age != DeviceAge.Under13 && world)
        )
    }
}

class Challenge internal constructor(val value: String, val expires: Long)
sealed class Proof {
    class Google(val idToken: String, val nonce: String) : Proof()
    class Key(val key: String) : Proof()

    internal fun fields(): Fields = when (this) {
        is Google -> mapOf("idToken" to idToken, "nonce" to nonce)
        is Key -> mapOf("key" to key)
    }
}

class AccountClient internal constructor(
    internal val game: String,
    private val storage: AccountStorage,
    private val api: AccountApi,
    private val consent: () -> Consent,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 },
    private val installation: InstallationStorage = storage
) {
    companion object {
        /** [installation] is the FamilyStorage given to SharingSession. Required for Star Sling. */
        fun open(
            context: Context,
            config: GameServicesConfig,
            base: String,
            installation: InstallationStorage? = null,
            consent: () -> Consent
        ): AccountClient {
            val game = config.gameId
            require(game == "star-sling" || game == "math-hyperdrive")
            require(game != "star-sling" || installation != null)
            val storage = CredentialStore(context.applicationContext, game)
            return AccountClient(
                game,
                storage,
                AccountHttp(base, game),
                consent,
                installation = installation ?: storage
            )
        }
    }

    private val mutex = Mutex()
    private suspend fun <T> serialized(block: () -> T): T = withContext(Dispatchers.IO) { mutex.withLock { block() } }

    suspend fun submitConsent(): Unit = serialized {
        val policy = consent().fields()
        val previous = storage.read()
        val cleared = previous - "session" - "attempts" - "policy"
        storage.write(cleared)
        if (installation.token == null && policy["saves"] != true) return@serialized
        val token = installation.credential {
            api.request("/v1/devices", null, null, null).string("token")
        }
        if (policy != consent().fields()) throw AccountUnavailable()
        val effective = api.request("/v3/eligibility", token, null, policy)
        if (effective != policy) throw AccountUnavailable()
        storage.write(cleared + mapOf("policy" to policy, "device" to token))
    }

    private fun eligible(state: Fields): String {
        val policy = consent().fields()
        val token = installation.token
        if (policy["saves"] != true || policy != state["policy"] ||
            token == null || state["device"] != token
        ) {
            throw AccountUnavailable()
        }
        return token
    }

    suspend fun current(): AccountSession? = serialized {
        val state = storage.read()
        eligible(state)
        state["session"]?.fields()?.let { AccountSession(this, it.string("account"), it.string("id")) }
    }

    private suspend fun challenge(path: String, field: String) = serialized {
        val state = storage.read()
        val result = api.request("/v3/auth/$path", eligible(state), null, emptyMap())
        eligible(state)
        Challenge(result.string(field), result.number("expires"))
    }

    suspend fun googleNonce() = challenge("nonce", "nonce")
    suspend fun createKey() = challenge("key", "key")
    suspend fun confirmSavedKey(key: String) = authenticate("auth/register", mapOf("key" to key, "saved" to true))
    suspend fun registerGoogle(proof: Proof.Google) = authenticate("auth/register", proof.fields())
    suspend fun enroll(proof: Proof) = authenticate("accounts/enroll", proof.fields())
    suspend fun recover(proof: Proof): Restored {
        val session = authenticate("auth/recover", proof.fields())
        return Restored(session, session.restore())
    }

    private suspend fun authenticate(path: String, body: Fields) = serialized {
        val state = storage.read() - "attempts"
        val token = eligible(state)
        storage.write(state - "session")
        val session = api.request("/v3/$path", token, null, body)
        eligible(state)
        install(state, session)
        AccountSession(this, session.string("account"), session.string("id"))
    }

    private fun install(state: Fields, session: Fields) {
        for (field in listOf("account", "id", "access", "refresh")) session.string(field)
        session.number("expires")
        session.number("refreshUntil")
        storage.write(state + ("session" to session))
    }

    internal suspend fun <T> useSession(id: String, block: Operation.() -> T): T = serialized {
        val state = storage.read()
        eligible(state)
        val session = state["session"]?.fields() ?: throw RecoveryRequired()
        if (session["id"] != id) throw RecoveryRequired()
        Operation(state, session).block()
    }

    internal inner class Operation(private var state: Fields, private var session: Fields) {
        fun requireWorld() {
            if (game != "star-sling" || state["policy"].fields()["world"] != true) {
                throw AccountUnavailable()
            }
            eligible(state)
        }

        val seconds get() = now()
        val attempts get() = state["attempts"]?.fields() ?: emptyMap()

        fun updateAttempts(entries: Fields) {
            state = if (entries.isEmpty()) state - "attempts" else state + ("attempts" to entries)
            storage.write(state)
        }

        val child get() = state["policy"].fields()["age"] == "under13"
        private val account = session.string("account")
        private val accounts get() = state["accounts"]?.fields() ?: emptyMap()
        val saves get() = accounts[account]?.fields() ?: emptyMap()

        fun updateSaves(changes: Fields) {
            val updated = if (changes.isEmpty()) accounts - account else accounts + (account to changes)
            state = state + ("accounts" to updated)
            storage.write(state)
        }

        fun clear() {
            state = state - "session" - "attempts"
            storage.write(state)
        }

        fun refresh() {
            val token = eligible(state)
            // A consumed refresh must never be replayed after a crash or lost reply.
            storage.write(state - "session" - "attempts")
            if (session.number("refreshUntil") <= now()) throw RecoveryRequired()
            val replacement = api.request(
                "/v3/auth/refresh",
                token,
                null,
                mapOf("refresh" to session.string("refresh"))
            )
            eligible(state)
            if (replacement["account"] != account || replacement["id"] != session["id"]) {
                throw IOException("Unexpected session")
            }
            install(state, replacement)
            session = replacement
            state = state + ("session" to replacement)
        }

        fun call(path: String, body: Fields? = emptyMap(), endsSession: Boolean = false): Fields {
            if (session.number("expires") <= now() + 15) refresh()
            val token = eligible(state)
            if (endsSession) clear()
            val result = try {
                api.request("/v3/$path", token, session.string("access"), body)
            } catch (failure: AccountRejected) {
                if (failure.status == 401 || failure.status == 403) clear()
                throw failure
            }
            if (!endsSession) eligible(state)
            return result
        }
    }
}
