package com.dirtyredz.starsling.accounts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.dirtyredz.starsling.Action
import com.dirtyredz.starsling.Label
import com.dirtyredz.starsling.sharing.Lilac

@Composable
internal fun CredentialScreen(key: Ticket, confirm: () -> Unit, cancel: () -> Unit, replacing: Boolean = false) {
    var saved by remember(key) { mutableStateOf(false) }
    Label("Save your recovery key", 22, title = true, lines = 2)
    SelectionContainer { Label(key.value, lines = Int.MAX_VALUE) }
    Label("Keep a copy away from this phone. Anyone with this key can open your account.", 16, lines = 5)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(saved, { saved = it })
        Label("I saved my key", lines = 2)
    }
    if (replacing) Label(Change.Rotate(key).confirmation().second, 16, lines = 5)
    Action(if (replacing) "Replace recovery key" else "Create my account", enabled = saved, onClick = confirm)
    Action("Cancel", Lilac, onClick = cancel)
}

@Composable
internal fun RecoveryScreen(
    controller: AccountController, attempt: Attempt, child: Boolean, enrollGoogle: Boolean,
    google: (suspend (String) -> String?)?, submit: (suspend () -> Outcome) -> Unit, cancel: () -> Unit
) {
    val create = attempt == Attempt.Create
    Label(when (attempt) {
        Attempt.Create -> "Create an account"
        Attempt.Recover -> "Recover my account"
        Attempt.Enroll -> "Confirm your login"
    }, 22, title = true, lines = 2)
    if (!child && (attempt != Attempt.Enroll || enrollGoogle)) {
        if (google == null) Label("Google sign-in is unavailable on this phone.", 16, lines = 3)
        else Action("Continue with Google") { submit { controller.google(attempt, google) } }
    }
    if (create) {
        Action("Create a recovery key", Lilac) { submit { controller.requestKey() } }
    } else if (attempt != Attempt.Enroll || !enrollGoogle) {
        var key by remember(attempt) { mutableStateOf("") }
        OutlinedTextField(key, { if (it.length <= 256) key = it }, Modifier.fillMaxWidth(),
            label = { Text("Recovery key") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation())
        Action("Use saved key", enabled = key.isNotBlank()) {
            val entered = key
            key = ""
            submit { controller.recover(entered, enroll = attempt == Attempt.Enroll) }
        }
    }
    Action("Cancel", Lilac, onClick = cancel)
}
