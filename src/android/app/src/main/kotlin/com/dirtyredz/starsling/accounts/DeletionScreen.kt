package com.dirtyredz.starsling.accounts

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalUriHandler
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.sharing.Coral
import com.dirtyredz.starsling.sharing.Lilac

private const val retained = "Device-only players stay. Separate Family names stay on the board. Ask a member to remove them or request a support review."

internal fun Change.completion() = when (this) {
    Change.Account -> "Account deleted. Your saved players and credentials are gone. $retained"
    Change.AllPlayers -> "All saved players deleted. You can set up saves again with your account. $retained"
    is Change.Player -> "Saved player deleted. Sign in again to use your other players. $retained"
    is Change.Rotate -> "Key replaced. Sign in again with your new key or Google if connected."
    Change.Here -> "Signed out on this phone."
    Change.Everywhere -> "Signed out everywhere."
    is Change.Revoke -> "Device access revoked. Check Account devices for the latest list."
}

internal fun Change.confirmation() = when (this) {
    Change.Account -> "Delete account forever" to
        "Permanently erase all account data, saved players, Store items and public scores. Every device will lose account and Family access. Your key and Google login will no longer open this account. Erasure may take up to 30 days."
    Change.AllPlayers -> "Delete all saved players" to
        "Permanently erase all saved Star Sling progress, pictures, collections and public scores. Linked devices lose access to saves and Family. Keep your account and login to set up saves again."
    is Change.Player -> "Delete saved player" to
        "Permanently erase $label, including progress, picture, collection and public score. All devices must sign in again. Your login and other players stay."
    Change.Here -> "Sign out here" to "Only this phone signs out. Your saves and Family membership stay."
    Change.Everywhere -> "Sign out everywhere" to "All devices must sign in again. Your saves and Family membership stay."
    is Change.Revoke -> "Revoke device access" to
        "$label will lose account and Family access. A replacement needs a new invitation. Saved progress stays in your account."
    is Change.Rotate -> "Replace recovery key" to "Your old key will stop working. All devices must sign in again."
}

@Composable
internal fun ConfirmChange(change: Change, dirty: Boolean, confirm: () -> Unit, cancel: () -> Unit, save: () -> Unit) {
    val (title, detail) = change.confirmation()
    Label("$title?", 22, title = true, lines = 3)
    Label(detail, lines = Int.MAX_VALUE)
    if (change is Change.Player || change == Change.AllPlayers || change == Change.Account) {
        Label("This cannot be undone. $retained", 16, lines = Int.MAX_VALUE)
    }
    if (dirty) {
        Label("Some changes are waiting to save. Save first to recover them elsewhere.", 16, lines = 6)
        Action("Save first", onClick = save)
    }
    Action(title, Coral, onClick = confirm)
    Action("Cancel", Lilac, onClick = cancel)
}

@Composable
internal fun AccountHelp() {
    val uri = LocalUriHandler.current
    var failed by remember { mutableStateOf(false) }
    fun open(path: String) {
        failed = runCatching { uri.openUri(BuildConfig.SCORE_BASE + path) }.isFailure
    }
    Panel {
        Label("Need help?", 21, title = true)
        Label("Request an ownership review in your browser. A reference alone cannot open or delete an account. Never send your recovery key.", 16, lines = 8)
        Action("Recovery help", Lilac) { open("/recovery-help") }
        Action("Request account deletion", Lilac) { open("/delete-account") }
        if (failed) Label("Could not open the browser.", lines = 3)
    }
}
