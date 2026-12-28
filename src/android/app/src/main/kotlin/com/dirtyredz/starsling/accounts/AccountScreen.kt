package com.dirtyredz.starsling.accounts

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import com.dirtyredz.gameservices.sharing.DeviceAge
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.Screen
import com.dirtyredz.starsling.session.StarSlingApplication
import com.dirtyredz.starsling.settings.*
import com.dirtyredz.starsling.sharing.Lilac
import kotlinx.coroutines.launch

@Composable
internal fun AccountScreen(model: GameViewModel, back: () -> Unit) {
    val board = model.board
    val age = board.consent.age
    TitledMenu("Account & recovery", back, board = false) {
        if (age == null) {
            Panel(Modifier.fillMaxWidth()) {
                Label(when {
                    board.state.age == null -> "Choose an age group before using online features."
                    !board.state.enabled -> "Online access is off. You can keep playing on this phone."
                    else -> "Play on this phone or join a private Family board."
                }, lines = 5)
                Action("Online options", enabled = !board.busy) {
                    if (model.screen == Screen.Boards) model.settings = SettingsRoute.Closed else model.boards()
                }
                Action("Keep playing offline", Lilac, onClick = back)
            }
        } else key(age) {
            GrownUpCheck("To manage account saves,") {
                val controller = model.getApplication<StarSlingApplication>().accounts.controller
                if (controller != null) {
                    AccountOptions(model, controller, board.state.age?.label.orEmpty(), age == DeviceAge.Under13)
                }
            }
        }
        AccountHelp()
    }
}

@Composable
private fun AccountOptions(model: GameViewModel, controller: AccountController, label: String, child: Boolean) {
    val scope = rememberCoroutineScope()
    val settings = controller.settings
    var outcome by remember(settings.generation) { mutableStateOf<Outcome>(Outcome.Ready) }
    var enrollGoogle by remember(settings.generation) { mutableStateOf(false) }
    var attempt by remember(settings.generation, controller.signedIn) { mutableStateOf<Attempt?>(null) }
    val epoch = controller.epoch
    var pending by remember(epoch, settings.generation) { mutableStateOf<Change?>(null) }
    var checking by remember { mutableStateOf(true) }

    fun submit(work: suspend () -> Outcome) {
        scope.launch {
            outcome = work()
            checking = false
        }
    }
    LifecycleStartEffect(controller, settings.generation) {
        if (!controller.busy) submit {
            val refreshed = controller.refresh()
            if (refreshed == Outcome.Ready) outcome else refreshed
        } else checking = false
        onStopOrDispose { }
    }

    Panel(Modifier.fillMaxWidth()) {
        Label("$label · This phone", 16)
        Label(if (child) "Family key recovery" else "Save to an account", 23, title = true, lines = 2)
        Label("Allow Star Sling to send this age group and your save permission. Changing permission signs you out.", 16, lines = 6)
        val action = when {
            child -> if (settings.enabled) "Turn recovery off" else "Allow key recovery"
            settings.enabled -> "Turn saving off"
            else -> "Allow saving"
        }
        Action(action, Lilac, !controller.busy) {
            settings.change(!settings.enabled)
        }
        if (settings.permission == Permission.Enabling || settings.permission == Permission.Disabling) {
            Label("Waiting for Star Sling to confirm your change.", 16, lines = 3)
            if (!controller.busy) Action("Try again") { submit { controller.refresh() } }
        }
    }
    val message = when (outcome) {
        Outcome.Verify -> "For your protection, sign in again. Choose the action again within five minutes."
        Outcome.RecoverFirst -> "We could not confirm the result. Recover your account and check your players and devices before trying again. If you cannot sign in, use Recovery help."
        Outcome.Cancelled -> "Sign-in cancelled."
        Outcome.WrongCredential -> "Couldn’t sign in. Check your key or try another login."
        Outcome.Expired -> "That request expired. Start again."
        Outcome.Unavailable -> "Account access is unavailable. Try again later."
        else -> null
    }
    if (message != null) Panel { Label(message, lines = Int.MAX_VALUE) }
    if (controller.busy) {
        Panel { Label("Please wait…") }
    } else if (!checking && settings.permission == Permission.On) {
        Panel(Modifier.fillMaxWidth()) {
            val result = outcome
            fun reset() {
                outcome = Outcome.Ready
                pending = null
                attempt = null
            }
            when {
                result is Outcome.Completed -> {
                    Label(result.message, lines = Int.MAX_VALUE)
                    Action("Back to Star Sling") { model.settings = SettingsRoute.Closed }
                    Action("Account & recovery", Lilac, onClick = ::reset)
                }
                result == Outcome.Verify || result == Outcome.RecoverFirst -> {
                    val google = if (child) null else googleSignIn(LocalActivity.current, BuildConfig.GOOGLE_CLIENT_ID)
                    RecoveryScreen(controller, Attempt.Recover, child, false, google, ::submit, ::reset)
                }
                controller.signedIn -> {
                    val saves = requireNotNull(model.saves)
                    val change = pending
                    if (change != null) {
                        ConfirmChange(change, saves.players.any { it.dirty }, {
                            pending = null
                            submit { controller.confirmChange(change, epoch) }
                        }, ::reset) {
                            reset()
                            saves.refresh()
                        }
                    } else if (result is Outcome.Replacement && result.epoch == epoch) {
                        CredentialScreen(result.ticket, {
                            submit { controller.confirmChange(Change.Rotate(result.ticket), epoch, saved = true) }
                        }, ::reset, replacing = true)
                    } else if (result is Outcome.Listing && result.epoch == epoch) {
                        DevicesScreen(result.devices, { pending = it }, ::reset)
                    } else {
                        Action("Account devices") { submit { controller.devices() } }
                        Action("Replace recovery key", Lilac) { submit { controller.replacement(epoch) } }
                        Action("Sign out here", Lilac) { pending = Change.Here }
                        Action("Sign out everywhere", Lilac) { pending = Change.Everywhere }
                        SavePreviewScreen(model, saves) { pending = it }
                        Action("Delete all saved players", Lilac) { pending = Change.AllPlayers }
                        Action("Delete account forever", Lilac) { pending = Change.Account }
                    }
                    Label("Signing in doesn’t add any players from this phone.", lines = 4)
                }
                result is Outcome.SaveKey && result.generation == settings.generation ->
                    CredentialScreen(result.ticket, { submit { controller.confirm(result, true) } }, ::reset)
                result is Outcome.ConfirmSetup -> {
                    Label("Set up your Star Sling saves", 22, title = true, lines = 3)
                    Label("Confirm your login again to use this account for Star Sling saves.", lines = 5)
                    Action("Continue") {
                        outcome = Outcome.Ready
                        enrollGoogle = result.google
                        attempt = Attempt.Enroll
                    }
                    Action("Try another login", Lilac, onClick = ::reset)
                }
                attempt == null -> {
                    Label("Keep your progress", 23, title = true, lines = 2)
                    if (!child) Action("Create an account") { attempt = Attempt.Create }
                    Action("Recover my account", Lilac) { attempt = Attempt.Recover }
                }
                else -> {
                    val google = if (child) null else googleSignIn(LocalActivity.current, BuildConfig.GOOGLE_CLIENT_ID)
                    RecoveryScreen(controller, requireNotNull(attempt), child, enrollGoogle, google, ::submit, ::reset)
                }
            }
        }
    }
}
