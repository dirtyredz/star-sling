package com.dirtyredz.starsling.accounts

import android.content.Context
import com.dirtyredz.gameservices.GameServicesConfig
import com.dirtyredz.gameservices.accounts.AccountClient
import com.dirtyredz.gameservices.accounts.Proof
import com.dirtyredz.gameservices.sharing.InstallationStorage

/** Holds the application's one account client. Builds without a score service have none. */
class AccountServices(base: String, open: (String) -> AccountClient) {
    val client = if (base.isBlank()) null else open(base)

    internal constructor(context: Context, base: String, installation: InstallationStorage, settings: ConsentSettings) :
        this(base, { origin ->
            AccountClient.open(context, GameServicesConfig("star-sling"), origin, installation) { settings.consent }
        }) {
        client?.let {
            val players = PlayerSaves(context, settings)
            saves = players
            controller = AccountController(settings, ClientSignIn(it, players))
        }
    }

    internal var saves: PlayerSaves? = null
        private set
    internal var controller: AccountController? = null
        private set
}

private class ClientSignIn(private val client: AccountClient, private val saves: PlayerSaves) : SignInService {
    override suspend fun submit() = client.submitConsent()
    override suspend fun signedIn() = client.current().also { saves.connect(it) } != null
    override suspend fun nonce() = client.googleNonce().let { Ticket(it.value, it.expires) }
    override suspend fun newKey() = client.createKey().let { Ticket(it.value, it.expires) }

    override suspend fun authenticate(attempt: Attempt, proof: Proof) {
        val session = when (attempt) {
            Attempt.Create -> when (proof) {
                is Proof.Google -> client.registerGoogle(proof)
                is Proof.Key -> client.confirmSavedKey(proof.key)
            }
            Attempt.Recover -> {
                val restored = client.recover(proof)
                saves.connect(restored.session, restored.profiles)
                return
            }
            Attempt.Enroll -> client.enroll(proof)
        }
        saves.connect(session)
    }
}
