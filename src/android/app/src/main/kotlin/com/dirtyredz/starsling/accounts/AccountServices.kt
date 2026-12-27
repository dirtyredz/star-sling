package com.dirtyredz.starsling.accounts

import android.content.Context
import com.dirtyredz.gameservices.GameServicesConfig
import com.dirtyredz.gameservices.accounts.AccountClient
import com.dirtyredz.gameservices.accounts.Consent
import com.dirtyredz.gameservices.sharing.InstallationStorage

/** Holds the application's one account client. Builds without a score service have none. */
class AccountServices(base: String, open: (String) -> AccountClient) {
    val client = if (base.isBlank()) null else open(base)

    /** Consent stays off until the account controls can ask for it. */
    constructor(context: Context, base: String, installation: InstallationStorage) : this(base, { origin ->
        AccountClient.open(context, GameServicesConfig("star-sling"), origin, installation) {
            Consent(age = null, saves = false)
        }
    })
}
