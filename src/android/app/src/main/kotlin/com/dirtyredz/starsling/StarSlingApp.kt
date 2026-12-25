package com.dirtyredz.starsling

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dirtyredz.starsling.play.*
import com.dirtyredz.starsling.players.LevelScreen
import com.dirtyredz.starsling.players.NameScreen
import com.dirtyredz.starsling.results.ResultScreen
import com.dirtyredz.starsling.scores.LeaderboardScreen
import com.dirtyredz.starsling.session.*

val Plum = Color(0xff302054)
val Cream = Color(0xfffff9eb)
val Gold = Color(0xffffcf47)
val LocalZoom = staticCompositionLocalOf { 1f }

@Composable
fun StarSlingApp(exitToBoard: (() -> Unit)?, onTextInput: () -> Unit, model: GameViewModel = viewModel()) {
    LifecycleStartEffect(model) {
        model.refresh()
        onStopOrDispose { }
    }
    val audio = rememberGameAudio(model.screen, model.improved)
    BackHandler(exitToBoard != null || model.screen != Screen.Names) {
        if (exitToBoard != null) exitToBoard() else model.back()
    }
    MaterialTheme {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Sky()
            val zoom = (minOf(maxWidth.value, maxHeight.value) / 410f).coerceIn(1f, 2f)
            CompositionLocalProvider(LocalZoom provides zoom) {
                Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                    // Outside the screen area, so tapping it never slings.
                    if (exitToBoard != null) {
                        if (model.screen == Screen.Playing) {
                            Button(onClick = exitToBoard, modifier = Modifier.align(Alignment.Start)
                                .fillMaxWidth(.30f).padding(start = 8.dp).height((56 * zoom).dp),
                                contentPadding = PaddingValues(4.dp), border = BorderStroke(3.dp, Plum),
                                colors = ButtonDefaults.buttonColors(containerColor = Cream)) {
                                Label("Back to\nFamily HQ", 14, lines = 2)
                            }
                        } else Box(Modifier.widthIn(max = (420 * zoom).dp).padding(horizontal = 16.dp)) {
                            Action("Back to Family HQ", Cream, onClick = exitToBoard)
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        when (model.screen) {
                            Screen.Names -> NameScreen(model, onTextInput, boardMode = exitToBoard != null)
                            Screen.Levels -> LevelScreen(model)
                            Screen.Playing -> PlayScreen(model, audio)
                            Screen.Results -> ResultScreen(model)
                            Screen.Scores -> LeaderboardScreen(model)
                            Screen.Error -> Action("Scores unavailable · Try again") { model.retryStorage() }
                            else -> CircularProgressIndicator(color = Cream)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Sky() {
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(
        listOf(Color(0xff4631ab), Color(0xff8562ed), Color(0xfff49acb), Color(0xffffbd9f))
    ))) {
        val unit = size.minDimension / 410
        repeat(84) { i ->
            val center = Offset(size.width * ((i * 37) % 89) / 89, size.height * ((i * 67) % 97) / 97)
            if (i % 7 == 0) star(center, 7 * unit, if (i % 2 == 0) Gold else Cream)
            else drawCircle(Cream.copy(alpha = .6f), (1 + i % 3 * .35f) * unit, center)
        }
        listOf(Color(0xffffcdd0), Color(0xffffe4c8), Cream).forEachIndexed { layer, color ->
            repeat(15) { i ->
                drawCircle(color, unit * (78 + i * 17 % 35),
                    Offset(size.width * i / 14, size.height + unit * (layer * 42 - 65 + (7 - kotlin.math.abs(i - 7)) * 10)))
            }
        }
    }
}

@Composable
fun Label(value: String, size: Int = 18, color: Color = Plum, title: Boolean = false, lines: Int = 1) {
    val fontSize = (size * LocalZoom.current).sp
    Text(value, color = color, fontSize = fontSize, lineHeight = fontSize * 1.15f,
        fontWeight = FontWeight.Black, fontFamily = if (title) FontFamily.Serif else FontFamily.SansSerif,
        maxLines = lines, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
}

@Composable
fun Action(text: String, color: Color = Gold, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()
        .heightIn(min = (56 * LocalZoom.current).dp), border = BorderStroke(3.dp, Plum),
        colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = Cream.copy(.6f))) {
        Label(text, 19, title = true)
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, color: Color = Cream, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape((26 * LocalZoom.current).dp)
    Column(modifier.shadow(5.dp, shape).background(color, shape).border(3.dp, Plum, shape)
        .padding((12 * LocalZoom.current).dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp), content = content)
}

@Composable
fun Menu(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.widthIn(max = (420 * LocalZoom.current).dp).fillMaxWidth()
        .verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}
