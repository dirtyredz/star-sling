package com.dirtyredz.starsling

import com.dirtyredz.starsling.gameplay.play.audio.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dirtyredz.starsling.gameplay.play.*
import com.dirtyredz.starsling.gameplay.results.ResultScreen
import com.dirtyredz.starsling.store.StoreScreen
import com.dirtyredz.starsling.players.PlayerHubScreen
import com.dirtyredz.starsling.players.LevelScreen
import com.dirtyredz.starsling.players.NameScreen
import com.dirtyredz.starsling.scores.LeaderboardScreen
import com.dirtyredz.starsling.session.*
import com.dirtyredz.starsling.settings.*
import com.dirtyredz.starsling.sharing.*

val Plum = Color(0xff302054)
val Cream = Color(0xfffff9eb)
val Gold = Color(0xffffcf47)
val LocalZoom = staticCompositionLocalOf { 1f }

@Composable
internal fun menuWidth(wide: Boolean) = if (wide) 1032.dp else 420.dp * LocalZoom.current

@Composable
fun StarSlingApp(exitToBoard: (() -> Unit)?, onTextInput: () -> Unit, model: GameViewModel = viewModel()) {
    LifecycleStartEffect(model) {
        model.refresh()
        if (exitToBoard == null) model.refreshPlayers()
        onStopOrDispose { }
    }
    val board = model.board
    LaunchedEffect(model.personalId, model.personal, exitToBoard != null) {
        if (model.personalId != null && (model.personal == null || exitToBoard != null)) model.switchPlayer()
    }
    if (exitToBoard == null && board.loaded) {
        val origin = board.databaseScope
        LaunchedEffect(origin) { model.seedPrimary(origin) }
    }
    val audio = rememberGameAudio(model.screen, model.improved, model.paused)
    BackgroundMusic()
    MaterialTheme {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (model.screen != Screen.Playing || model.settings.covered) Sky(Scene.SunsetClouds)
            val zoom = (minOf(maxWidth.value, maxHeight.value) / 410f).coerceIn(1f, 2f)
            CompositionLocalProvider(LocalZoom provides zoom) {
                SettingsHost(model, exitToBoard) { openSettings ->
                    if (model.screen == Screen.Playing) PlayScreen(model, audio, exitToBoard, openSettings)
                    else if (model.screen == Screen.Scores) LeaderboardScreen(model, exitToBoard, openSettings)
                    else if (model.screen == Screen.Store) StoreScreen(model, exitToBoard, openSettings)
                    else if (model.screen == Screen.Hub) PlayerHubScreen(model, exitToBoard, openSettings)
                    else if (model.screen == Screen.Boards) BoardScreen(model, onTextInput, exitToBoard, openSettings)
                    else MenuPage(exitToBoard, openSettings,
                        back = model::back.takeIf { model.screen in listOf(Screen.Levels, Screen.Results) }) {
                        when (model.screen) {
                            Screen.Names -> NameScreen(model, onTextInput, boardMode = exitToBoard != null)
                            Screen.Levels -> LevelScreen(model, boardMode = exitToBoard != null)
                            Screen.Results -> ResultScreen(model, boardMode = exitToBoard != null)
                            Screen.Error -> Action("Scores unavailable · Try again") { model.retryStorage(boardMode = exitToBoard != null) }
                            else -> CircularProgressIndicator(color = Cream)
                        }
                    }
                }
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
        Label(text, 19, title = true, lines = 3)
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, color: Color = Cream,
          padding: PaddingValues = PaddingValues((12 * LocalZoom.current).dp), gap: Dp = 5.dp,
          content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape((26 * LocalZoom.current).dp)
    Column(modifier.shadow(5.dp, shape).background(color, shape).border(3.dp, Plum, shape)
        .padding(padding), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(gap), content = content)
}

@Composable
fun Menu(page: Any? = null, wide: Boolean = false,
         content: @Composable ColumnScope.() -> Unit) {
    val scroll = key(page) { rememberScrollState() }
    Column(Modifier.widthIn(max = menuWidth(wide)).fillMaxWidth()
        .verticalScroll(scroll).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}
