package com.dirtyredz.starsling.accounts

import androidx.compose.runtime.*
import com.dirtyredz.gameservices.accounts.AccountRejected
import com.dirtyredz.gameservices.accounts.Proof
import com.dirtyredz.gameservices.sharing.DeviceAge
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal class Ticket(val value: String, val expires: Long)
internal enum class Attempt { Create, Recover, Enroll }

internal interface SignInService {
    suspend fun submit()
    suspend fun signedIn(): Boolean
    suspend fun nonce(): Ticket
    suspend fun newKey(): Ticket
    suspend fun authenticate(attempt: Attempt, proof: Proof)
}

internal sealed interface Outcome {
    object Ready : Outcome
    object Cancelled : Outcome
    object Expired : Outcome
    object Unavailable : Outcome
    object WrongCredential : Outcome
    class ConfirmSetup(val google: Boolean) : Outcome
    class SaveKey(val ticket: Ticket, val generation: Int) : Outcome
}

/** One exchange at a time across phone windows. Only the requesting window receives a key. */
internal class AccountController(
    val settings: ConsentSettings,
    private val service: SignInService,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 }
) {
    var busy by mutableStateOf(false)
        private set
    private var authenticated by mutableIntStateOf(-1)
    val signedIn get() = authenticated == settings.generation && settings.permission == Permission.On

    suspend fun refresh(allow: Boolean = settings.enabled): Outcome {
        if (settings.age == null) return Outcome.Cancelled
        if (allow != settings.enabled) settings.change(allow)
        return run {
            if (settings.permission == Permission.Enabling || settings.permission == Permission.Disabling) {
                service.submit()
                checkActive()
                settings.acknowledged()
            }
            authenticated = if (settings.enabled && service.signedIn()) generation else -1
            Outcome.Ready
        }
    }

    suspend fun requestKey() = run {
        requireAccess(Attempt.Create)
        val ticket = service.newKey()
        if (ticket.expires <= now()) Outcome.Expired else Outcome.SaveKey(ticket, generation)
    }

    suspend fun confirm(key: Outcome.SaveKey, saved: Boolean) = run {
        requireAccess(Attempt.Create)
        when {
            !saved || key.generation != generation -> Outcome.Cancelled
            key.ticket.expires <= now() -> Outcome.Expired
            else -> exchange(Attempt.Create, Proof.Key(key.ticket.value))
        }
    }

    suspend fun recover(key: String, enroll: Boolean = false) = run {
        val attempt = if (enroll) Attempt.Enroll else Attempt.Recover
        requireAccess(attempt)
        if (key.isBlank()) Outcome.WrongCredential else exchange(attempt, Proof.Key(key.trim()))
    }

    suspend fun google(attempt: Attempt, token: (suspend (String) -> String?)?) = run {
        requireAccess(attempt)
        if (settings.age == DeviceAge.Under13 || token == null) return@run Outcome.Unavailable
        val nonce = service.nonce()
        checkActive()
        if (nonce.expires <= now()) return@run Outcome.Expired
        val result = token(nonce.value) ?: return@run Outcome.Cancelled
        checkActive()
        if (nonce.expires <= now()) Outcome.Expired else exchange(attempt, Proof.Google(result, nonce.value))
    }

    private inner class Operation(val generation: Int) {
        suspend fun checkActive() {
            currentCoroutineContext().ensureActive()
            if (settings.generation != generation || settings.age == null) throw Stale()
        }

        suspend fun requireAccess(attempt: Attempt) {
            checkActive()
            if (settings.permission != Permission.On || signedIn ||
                settings.age == DeviceAge.Under13 && attempt != Attempt.Recover) throw Stale()
        }

        suspend fun exchange(attempt: Attempt, proof: Proof): Outcome {
            requireAccess(attempt)
            try {
                service.authenticate(attempt, proof)
            } catch (error: AccountRejected) {
                if (error.decision == "enrollment_required" && settings.age != DeviceAge.Under13 &&
                    attempt != Attempt.Enroll) return Outcome.ConfirmSetup(proof is Proof.Google)
                throw error
            }
            checkActive()
            authenticated = generation
            return Outcome.Ready
        }
    }

    private class Stale : Exception()

    private suspend fun run(block: suspend Operation.() -> Outcome): Outcome {
        if (busy || settings.age == null) return Outcome.Cancelled
        busy = true
        val operation = Operation(settings.generation)
        return try {
            operation.block().also { operation.checkActive() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Stale) {
            Outcome.Cancelled
        } catch (error: AccountRejected) {
            when (error.status) {
                400, 401, 409, 422 -> Outcome.WrongCredential
                410 -> Outcome.Expired
                else -> Outcome.Unavailable
            }
        } catch (_: Exception) {
            Outcome.Unavailable
        } finally {
            busy = false
        }
    }
}
