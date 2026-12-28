package com.dirtyredz.starsling.gameplay.play

import com.dirtyredz.starsling.gameplay.play.audio.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.game.*
import com.dirtyredz.starsling.session.GameViewModel

private class Display(run: RunEngine) {
    var heard = Heard(run)
    var level = 0
    var angle = -Difficulty.limit
}

@Composable
fun PlayScreen(model: GameViewModel, audio: GameAudio, exitToBoard: (() -> Unit)?, openSettings: () -> Unit) {
    val run = model.run
    val player = requireNotNull(model.player)
    val owner = LocalLifecycleOwner.current
    val display = remember(run) { Display(run) }
    var tick by remember { mutableLongStateOf(0) }
    var level by remember(run) { mutableIntStateOf(run.level) }
    var popped by remember(run) { mutableIntStateOf(run.popped) }
    var score by remember(run) { mutableIntStateOf(run.score) }
    var aiming by remember(run) { mutableStateOf(run.stage == Stage.Aim) }

    LaunchedEffect(owner, run, model.paused) {
        if (model.paused) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            run.pause()
            while (true) {
                withFrameNanos { frame ->
                    tick = frame
                    run.frame(frame)
                    val heard = Heard(run)
                    runCues(display.heard, heard).forEach { audio.play(it.cue, it.rate, frame) }
                    display.heard = heard
                    level = run.level
                    popped = run.popped
                    score = run.score
                    aiming = run.stage == Stage.Aim
                }
                if (run.stage == Stage.Finished) {
                    model.finish(run, boardMode = exitToBoard != null)
                    break
                }
            }
        }
    }

    val inventory = model.inventory
    Sky(inventory.background.scene) {
        tick
        run.flightElapsedNanos
    }
    val unit = LocalZoom.current
    // The launch surface is the whole screen; buttons consume their own taps first.
    Column(Modifier.fillMaxSize().pointerInput(run, model.paused) {
        if (!model.paused) awaitEachGesture {
            awaitFirstDown().consume()
            run.fire(display.angle, display.level)
        }
    }.safeDrawingPadding()) {
        if (exitToBoard != null) ReturnButton(exitToBoard)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(8.dp)) {
            val wide = maxWidth > maxHeight
            val side = if (wide) maxWidth * .23f else minOf(maxWidth * .30f, (130 * unit).dp)
            Box(Modifier.fillMaxSize().padding(horizontal = if (wide) side else 0.dp,
                vertical = if (wide) 0.dp else (52 * unit).dp)) {
                PlayfieldCanvas(run, { tick }, inventory.launcher.style, inventory.balloons.style) {
                    display.angle = it
                    display.level = if (run.stage == Stage.Aim) run.level else 0
                }
            }
            Column(Modifier.align(if (wide) Alignment.CenterStart else Alignment.TopStart).width(side),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (wide) Label("Level $level", 21, Gold, true, lines = 3)
                Panel(Modifier.fillMaxWidth()) {
                    PlayerPictureArt(model.picture(player), 36)
                    Label(player.display, 16)
                    Label("TOTAL", 14)
                    Label(score.toString(), 21, title = true)
                    if (wide) Label("$popped/${Difficulty.count}", 16)
                }
                if (!wide) {
                    Spacer(Modifier.height(8.dp))
                    Label("Level $level", if (level < 100) 18 else 15, Gold, true, lines = 3)
                    Label("$popped/${Difficulty.count}", 16, Cream, lines = 2)
                }
            }
            Box(Modifier.align(if (wide) Alignment.BottomEnd else Alignment.BottomCenter)
                .width(if (wide) side else (300 * unit).dp)) {
                Panel(Modifier.fillMaxWidth(), Gold) {
                    val message = when {
                        aiming -> "Tap to launch"
                        popped == Difficulty.count -> "Level clear!"
                        else -> "Pop all 30 to advance"
                    }
                    Label(message, 16, lines = 2)
                }
            }
            Column(Modifier.align(Alignment.TopEnd).width(side), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Panel(Modifier.fillMaxWidth()) { Label("★ BEST", 14); Label(model.best.toString(), 21) }
                if (!model.paused) Action("Ⅱ", Cream) { model.paused = true }
            }
            if (model.paused) {
                Panel(Modifier.align(Alignment.Center).widthIn(max = (310 * unit).dp)
                    .verticalScroll(rememberScrollState())) {
                    Label("Paused", 28, title = true)
                    Action("Resume") { model.paused = false }
                    Action("⚙  Settings", Cream, onClick = openSettings)
                    if (exitToBoard == null) Action("Return to player", Cream) { model.returnToPlayer() }
                    else Action("Switch player", Cream) { model.switchPlayer() }
                }
            }
        }
    }
}

@Composable
private fun ReturnButton(onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth(.30f).padding(start = 8.dp)
        .heightIn(min = (56 * LocalZoom.current).dp),
        contentPadding = PaddingValues(4.dp), border = BorderStroke(3.dp, Plum),
        colors = ButtonDefaults.buttonColors(containerColor = Cream)) {
        Label("Back to\nFamily HQ", 14, lines = 2)
    }
}
