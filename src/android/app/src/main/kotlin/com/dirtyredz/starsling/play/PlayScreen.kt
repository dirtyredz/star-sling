package com.dirtyredz.starsling.play

import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.game.*
import com.dirtyredz.starsling.session.GameViewModel

private class Display { var angle = -Difficulty.limit }

@Composable
fun PlayScreen(model: GameViewModel) {
    val run = model.run
    val player = requireNotNull(model.player)
    val owner = LocalLifecycleOwner.current
    val display = remember(run) { Display().apply { angle = run.angle } }
    var tick by remember { mutableLongStateOf(0) }
    var score by remember { mutableIntStateOf(run.score) }
    var level by remember { mutableIntStateOf(run.level) }
    var balloon by remember { mutableIntStateOf(run.balloon) }
    var pop by remember { mutableLongStateOf(-1) }
    val praise by remember { derivedStateOf { pop >= 0 && tick - pop < 600_000_000 } }

    LaunchedEffect(owner, run, model.paused) {
        if (model.paused) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            run.pause()
            while (true) {
                withFrameNanos {
                    tick = it
                    run.frame(it)
                    if (run.score != score) {
                        score = run.score
                        level = run.level
                        balloon = run.balloon
                        pop = it
                    }
                }
                if (run.stage == Stage.Miss) {
                    model.finish()
                    break
                }
            }
        }
    }

    val unit = LocalZoom.current
    BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
        val wide = maxWidth > maxHeight
        val side = if (wide) maxWidth * .23f else minOf(maxWidth * .30f, (130 * unit).dp)
        Box(Modifier.fillMaxSize().pointerInput(run, model.paused) {
            if (!model.paused) awaitEachGesture {
                awaitFirstDown().consume()
                run.fire(display.angle)
            }
        }) {
            Box(Modifier.fillMaxSize().padding(horizontal = if (wide) side else 0.dp,
                vertical = if (wide) 0.dp else (52 * unit).dp)) {
                PlayfieldCanvas(run, { tick }, { if (praise) (tick - pop) / 600_000_000f else 1f }) {
                    display.angle = it
                }
            }
            Column(Modifier.align(if (wide) Alignment.CenterStart else Alignment.TopStart).width(side),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (wide) Label("Star Sling", 23, Gold, true)
                Panel(Modifier.fillMaxWidth()) {
                    Animal(player.key, 36)
                    Label(player.display, 16)
                    Label("Level $level", 16)
                    Label("$balloon/${Difficulty.count}", 23, title = true)
                }
            }
            Box(Modifier.align(if (wide) Alignment.BottomEnd else Alignment.BottomCenter)
                .width(if (wide) side else (300 * unit).dp)) {
                Panel(Modifier.fillMaxWidth(), Gold) { Label("Tap anywhere to sling", 16, lines = 2) }
            }
            if (praise) Box(Modifier.align(if (wide) Alignment.CenterEnd else Alignment.Center)
                .width(if (wide) side else (200 * unit).dp), contentAlignment = Alignment.Center) {
                Label("+1  Star shot!", 23, Gold, true, 2)
            }
        }
        Column(Modifier.align(Alignment.TopEnd).width(side), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Panel(Modifier.fillMaxWidth()) { Label("★ BEST", 14); Label(model.best.toString(), 21) }
            if (!model.paused) Action("Ⅱ", Cream) { model.paused = true }
        }
        if (model.paused) {
            Panel(Modifier.align(Alignment.Center).widthIn(max = (310 * unit).dp)) {
                Label("Paused", 28, title = true)
                Action("Resume") { model.paused = false }
                Action("Switch player", Cream) { model.switchPlayer() }
            }
        }
    }
}
