package com.dirtyredz.starsling.accounts

import com.dirtyredz.starsling.players.profiles.*
import androidx.compose.runtime.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.sharing.Lilac
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun SavePreviewScreen(model: GameViewModel, saves: PlayerSaves, delete: (Change.Player) -> Unit) {
    val api = saves.active ?: return
    val scope = rememberCoroutineScope()
    val device = model.deviceProgress()
    var preview by remember(api.account, model.player) { mutableStateOf<SavePreview?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    fun submit(task: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = false
        scope.launch {
            try {
                task()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                preview = null
                error = true
            } finally {
                busy = false
            }
        }
    }

    val summary = preview
    if (busy) {
        Label("Please wait…")
    } else if (summary != null) {
        Label("Save summary", 23, title = true)
        Record("This phone", summary.device)
        summary.current?.let { Record("Account", it.data) }
        Record("Keep", summary.result)
        Label("Keep this phone’s picture and gear and all unlocked items. The original phone history stays here.", 16, lines = 6)
        Action("Save ${summary.device.label} to account") {
            submit {
                if (summary.previous?.review != true) check(model.deviceProgress() == summary.device)
                val saved = saves.confirm(summary)
                preview = null
                model.selectPersonal(saved.localId)
            }
        }
        if (summary.current != null && summary.previous?.review != true) {
            Action("Save as a separate player", Lilac) {
                submit { preview = saves.preview(summary.device, null) }
            }
        }
        Action("Cancel", Cream) { preview = null }
    } else {
        Label("Set up your Star Sling saves", 22, title = true, lines = 3)
        if (error || saves.failed) {
            Label("Couldn’t finish saving. Your changes stay on this phone.", 16, lines = 4)
            Action("Try again") { error = false; saves.refresh() }
        }
        if (model.board.joined) Label("Personal players can’t be played or saved while this phone is on a family board.", lines = 4)
        else if (device == null) Label("Choose a player on this phone and open Account from their hub to save them.", 16, lines = 5)
        else {
            Record("This phone", device)
            Action("Save as a separate player") { submit { preview = saves.preview(device, null) } }
            Label("Combine only if both saves are yours. Matching names don’t link players.", 16, lines = 4)
        }
        val available = saves.available
        if (available == null && !saves.failed) Label("Checking for saves…")
        if (!available.isNullOrEmpty()) {
            Label("Your account", 22, title = true)
            val numbers = saves.numbers
            available.forEach { remote ->
                val local = saves.players.find { it.profile == remote.id }
                val label = local?.data?.label ?: remote.data.label
                Record("Account ${numbers.of(remote.id)}", remote.data.copy(label = label))
                Label(lastSaved(remote.saved), 15)
                Action("Delete saved player", Lilac) {
                    delete(numbers.deletion(remote.id, label, remote.data.level))
                }
                if (device != null && local?.dirty != true) {
                    Action("Combine these saves", Lilac) {
                        submit { preview = saves.preview(device, remote.id) }
                    }
                }
            }
            Label("Restore saved pictures, scores, levels and items. Changes still waiting on another phone won’t appear here.", 16, lines = 6)
            Action("Restore all players") {
                submit {
                    saves.restoreAll()
                    if (!model.board.joined) {
                        model.settings = com.dirtyredz.starsling.settings.SettingsRoute.Closed
                        model.switchPlayer()
                    }
                }
            }
        }
        saves.players.filter { it.review && !model.board.joined }.forEach { local ->
            Record("Changed on another phone", local.data)
            Action("Review changes") {
                submit { preview = saves.preview(local.data, local.profile) }
            }
        }
    }
}

@Composable
private fun Record(source: String, data: Progress) {
    PlayerPictureArt(data.portrait, 48)
    Label("$source · ${data.label}", 18, lines = 3)
    Label("Level ${data.level} · Best ${data.best} · ${data.gear.owned.size} items", 16, lines = 3)
    Label(data.gear.selected.joinToString(" · ") { it.title }, 15, lines = 3)
    if (data.best > 9999) Label("Scores above 9,999 stay on this phone.", 15, lines = 3)
}
