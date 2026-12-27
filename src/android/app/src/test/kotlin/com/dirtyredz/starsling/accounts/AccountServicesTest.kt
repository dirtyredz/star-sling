package com.dirtyredz.starsling.accounts

import org.junit.Assert.assertNull
import org.junit.Test

class AccountServicesTest {
    @Test fun blankAudienceHasNoGoogleProvider() {
        assertNull(googleSignIn(null, ""))
    }

    @Test fun fixtureBuildNeverOpensTheAccountClient() {
        assertNull(AccountServices("") { error("Opened for $it") }.client)
    }
}
