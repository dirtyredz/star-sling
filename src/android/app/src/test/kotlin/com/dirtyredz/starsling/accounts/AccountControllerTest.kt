package com.dirtyredz.starsling.accounts

import com.dirtyredz.gameservices.accounts.AccountRejected
import com.dirtyredz.gameservices.accounts.Proof
import com.dirtyredz.starsling.sharing.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AccountControllerTest {
    private val phone = Installation(false, Membership(null), true, age = DeviceAge.Adult)
    private val settings = ConsentSettings(phone)
    private var time = 100L
    private var submits = 0
    private var nonces = 0
    private var reject: AccountRejected? = null
    private val attempts = mutableListOf<Pair<Attempt, Proof>>()
    private val fake = object : SignInService {
        override suspend fun submit() { submits++ }
        override suspend fun signedIn() = false
        override suspend fun nonce() = Ticket("nonce-${++nonces}", time + 10)
        override suspend fun newKey() = Ticket("saved", time + 10)
        override suspend fun authenticate(attempt: Attempt, proof: Proof) {
            attempts.add(attempt to proof)
            reject?.let { throw it }
        }
    }
    private val controller = AccountController(settings, fake) { time }

    @Test fun unchangedConsentNeverInvalidatesTheSession() = runBlocking {
        controller.refresh()
        assertEquals(0, submits)
        controller.refresh(true)
        controller.refresh(true)
        AccountController(ConsentSettings(phone, Permission.On), fake).refresh()
        assertEquals(1, submits)
        controller.refresh(false)
        controller.refresh()
        assertEquals(2, submits)
    }

    @Test fun restrictedWindowsDiscardProofAndDoNotCallProviders() = runBlocking {
        controller.refresh(true)
        assertEquals(Outcome.Cancelled, controller.google(Attempt.Recover) {
            settings.device(phone.copy(enabled = false))
            "late"
        })
        controller.refresh(true)
        controller.google(Attempt.Create) { error("Provider launched") }
        controller.recover("key")
        assertEquals(1, submits)
        assertEquals(1, nonces)
        assertTrue(attempts.isEmpty())
        assertFalse(controller.signedIn)
    }

    @Test fun privateFamilyChildCanOnlyRecoverWithAnExistingKey() = runBlocking {
        settings.device(phone.copy(age = DeviceAge.Under13, membership = Membership(5, termsVersion)))
        controller.refresh(true)
        controller.google(Attempt.Recover) { error("Provider launched") }
        controller.requestKey()
        controller.recover("key", enroll = true)
        assertTrue(attempts.isEmpty())
        assertEquals(0, nonces)
        controller.recover("key")
        assertEquals(Attempt.Recover, attempts.single().first)
        assertTrue(controller.signedIn)
        settings.device(phone)
        assertFalse(controller.signedIn)
    }

    @Test fun keyMustBeSavedCurrentAndUnexpired() = runBlocking {
        controller.refresh(true)
        val key = controller.requestKey() as Outcome.SaveKey
        assertEquals(Outcome.Cancelled, controller.confirm(key, false))
        time += 10
        assertEquals(Outcome.Expired, controller.confirm(key, true))
        val other = controller.requestKey() as Outcome.SaveKey
        controller.refresh(false)
        controller.refresh(true)
        assertEquals(Outcome.Cancelled, controller.confirm(other, true))
        assertTrue(attempts.isEmpty())
        controller.confirm(controller.requestKey() as Outcome.SaveKey, true)
        assertEquals(Attempt.Create, attempts.single().first)
        assertEquals("saved", (attempts.single().second as Proof.Key).key)
    }

    @Test fun noProviderCancelExpiryAndWrongCredentialNeverCreate() = runBlocking {
        controller.refresh(true)
        assertEquals(Outcome.Unavailable, controller.google(Attempt.Create, null))
        assertEquals(0, nonces)
        assertEquals(Outcome.Cancelled, controller.google(Attempt.Create) { null })
        assertEquals(Outcome.Expired, controller.google(Attempt.Create) { time += 11; "late" })
        reject = AccountRejected(401, "switch_credential")
        assertEquals(Outcome.WrongCredential, controller.recover("wrong"))
        assertEquals(Outcome.WrongCredential, controller.google(Attempt.Recover) { "wrong" })
        assertEquals(listOf(Attempt.Recover, Attempt.Recover), attempts.map { it.first })
        assertEquals(3, nonces)
        assertFalse(controller.signedIn)
    }

    @Test fun enrollmentNeedsConfirmationAndFreshGoogleProof() = runBlocking {
        controller.refresh(true)
        reject = AccountRejected(409, "enrollment_required")
        assertTrue((controller.google(Attempt.Recover) { "first" } as Outcome.ConfirmSetup).google)
        assertEquals(1, attempts.size)
        reject = null
        controller.google(Attempt.Enroll) { "second" }
        assertEquals(listOf(Attempt.Recover, Attempt.Enroll), attempts.map { it.first })
        assertEquals(listOf("nonce-1", "nonce-2"), attempts.map { (it.second as Proof.Google).nonce })
        assertTrue(controller.signedIn)
    }

    @Test fun enrollmentRequiresKeyReentry() = runBlocking {
        controller.refresh(true)
        reject = AccountRejected(409, "enrollment_required")
        assertFalse((controller.recover("first") as Outcome.ConfirmSetup).google)
        reject = null
        controller.recover("second", enroll = true)
        assertEquals(Attempt.Enroll, attempts.last().first)
        assertEquals("second", (attempts.last().second as Proof.Key).key)
    }
}
