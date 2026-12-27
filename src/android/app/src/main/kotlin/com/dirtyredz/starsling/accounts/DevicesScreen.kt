package com.dirtyredz.starsling.accounts

import androidx.compose.runtime.Composable
import com.dirtyredz.gameservices.accounts.Devices
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.sharing.Lilac
import java.text.DateFormat
import java.util.Date

@Composable
internal fun DevicesScreen(list: Devices, choose: (Change) -> Unit, back: () -> Unit) {
    Label("Account devices", 22, title = true)
    val format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    list.devices.forEachIndexed { index, device ->
        val here = device.id == list.current
        val title = if (here) "This phone" else "Device ${index + 1}"
        val seen = format.format(Date(device.lastSeen * 1000))
        Label(title, title = true)
        Label(if (device.signedIn) "Signed in" else "Signed out")
        Label("Last seen $seen", 16, lines = 3)
        Label("Last sign-in " + format.format(Date(device.authenticated * 1000)), 16, lines = 3)
        if (!here) Action("Revoke $title", Lilac) {
            choose(Change.Revoke(device.id, "$title, last seen $seen"))
        }
    }
    Action("Back to account", onClick = back)
}
