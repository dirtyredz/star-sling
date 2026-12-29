package com.dirtyredz.starsling.settings.update

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirtyredz.starsling.Label
import com.dirtyredz.starsling.settings.MenuAction

internal val UpdateState.showCheck: Boolean get() = this is Idle

@Composable
internal fun UpdatePanel(flow: UpdateFlow, window: Any, canInstall: Boolean, install: () -> Unit) {
    val state = flow.state
    val message = when (state) {
        is Idle -> state.message
        Checking -> "Checking for updates..."
        is Offered -> if (state.retry) "Download failed. Try again." else "Star Sling ${state.tag} is available."
        is Downloading -> when {
            state.total != null -> "Downloading ${state.bytes * 100 / state.total}%"
            state.bytes > 0 -> "Downloading... ${state.bytes} bytes"
            else -> "Downloading..."
        }
        Verifying -> "Verifying..."
        is Ready -> state.message
        is Permission -> "Waiting for install permission..."
        is Installing -> "Follow Android's instructions to finish."
    }
    if (message.isNotEmpty()) Label(message, 16, lines = Int.MAX_VALUE)
    when (state) {
        is Offered -> MenuAction(if (state.retry) "Retry download" else "Download",
            enabled = canInstall, click = { flow.download(window) })
        is Transfer -> {
            val total = (state as? Downloading)?.total
            if (state is Downloading && total != null) {
                LinearProgressIndicator(progress = { state.bytes.toFloat() / total }, modifier = Modifier.fillMaxWidth())
            } else {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
        is Ready -> MenuAction("Install", enabled = canInstall, click = install)
        else -> Unit
    }
    if (state.showCheck) {
        MenuAction("Check for updates", click = { flow.check(window) })
    }
}
