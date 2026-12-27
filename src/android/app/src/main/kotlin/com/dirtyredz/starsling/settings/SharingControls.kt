package com.dirtyredz.starsling.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.session.SharingSession
import com.dirtyredz.starsling.sharing.DeviceAge
import com.dirtyredz.starsling.sharing.Lilac

internal class Question(val left: Int = (6..9).random(), val right: Int = (6..9).random()) {
    val answer = left * right
    val options = listOf(answer - left, answer, answer + right).shuffled()
}

@Composable
internal fun GrownUpCheck(prompt: String, content: @Composable () -> Unit) {
    var question by remember { mutableStateOf(Question()) }
    var unlocked by remember { mutableStateOf(false) }
    var retry by remember { mutableStateOf(false) }
    if (!unlocked) {
        Panel(Modifier.fillMaxWidth()) {
            Label("Grown-ups only", 24, title = true)
            Label(prompt, 16, lines = 2)
            Label("solve ${question.left} × ${question.right}.", 20)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                question.options.forEach { option ->
                    Box(Modifier.weight(1f)) {
                        Action(option.toString(), Lilac) {
                            if (option == question.answer) unlocked = true
                            else {
                                question = Question()
                                retry = true
                            }
                        }
                    }
                }
            }
            if (retry) Label("Please try again.", 15)
        }
        return
    }
    content()
}

@Composable
fun SharingControls(board: SharingSession, showSwitch: Boolean, content: @Composable () -> Unit) =
    GrownUpCheck("To share, invite or remove a name,") {
        val enabled = board.state.enabled
        if (showSwitch) Panel(Modifier.fillMaxWidth()) {
            Label("Family sharing", 24, title = true)
            Label(board.state.age?.label.orEmpty() + " · this device", 15)
            Action("Change age group", Lilac, !board.busy) { board.clearAge() }
            Column(Modifier.fillMaxWidth().background(if (enabled) Color(0xffa6f4e4) else Lilac,
                RoundedCornerShape(16.dp)).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Label("Online access", 18) }
                    Label(if (enabled) "On" else "Off", 16)
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = enabled, enabled = !board.busy, onCheckedChange = { board.toggle() })
                }
                val names = if (board.state.age == DeviceAge.Under13) "picked names" else "names"
                Label(if (enabled) "Turn off to stop sending $names, pictures and scores." else "Local play only. Nothing is shared.", 15, lines = 4)
            }
        }
        if (enabled) content()
    }
