package com.dirtyredz.starsling.accounts

import com.dirtyredz.gameservices.accounts.Consent
import com.dirtyredz.gameservices.sharing.DeviceAge as Age
import com.dirtyredz.starsling.sharing.*
import org.junit.Assert.*
import org.junit.Test

class ConsentSettingsTest {
    private val device = Installation(false, Membership(null), true, age = DeviceAge.Teen)

    @Test fun permissionsStartOffAndFollowTheDevice() {
        val settings = ConsentSettings(device)
        assertEquals(Consent(Age.Teen, false, false), settings.consent)
        settings.change(true)
        assertEquals(Consent(Age.Teen, true, false), settings.consent)
        settings.acknowledged()
        settings.device(device.copy(membership = Membership(4, termsVersion)))
        assertEquals(Permission.On, settings.permission)
        settings.device(device.copy(age = DeviceAge.Adult))
        assertEquals(Consent(Age.Adult, false, false), settings.consent)
        assertEquals(Permission.Disabling, settings.permission)
    }

    @Test fun skippedDisabledAndUnverifiedChildDevicesCannotOptIn() {
        val child = device.copy(age = DeviceAge.Under13)
        val joined = child.copy(membership = Membership(4, termsVersion))
        for (blocked in listOf(device.copy(age = null), device.copy(enabled = false), child,
            joined.copy(provisional = true), joined.copy(membership = Membership(4)))) {
            val settings = ConsentSettings(blocked)
            settings.change(true)
            assertEquals(Consent(null, false, false), settings.consent)
        }
        assertEquals(Age.Under13, joined.accountAge())
    }
}
