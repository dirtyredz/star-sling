package com.dirtyredz.starsling.sharing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.gameplay.play.PlayerPictureArt
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.session.GameViewModel

internal const val sharedGear = "Unlocked gear and reached levels are shared with Family."

@Composable
private fun Summary(name: PlayerName, picture: PlayerPicture?, score: Int?, status: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        PlayerPictureArt(picture ?: PlayerPicture.fallback(name), 46)
        Column(Modifier.weight(1f)) {
            Label(name.display, 20, title = true, lines = 2)
            if (score != null) Label("Best $score", 15)
        }
        if (status.isNotEmpty()) Label(status, 15, Color(0xff185846))
    }
}

@Composable
private fun Picks(options: List<Pair<String, PlayerPicture>>, enabled: Boolean, pick: (String) -> Unit) {
    options.chunked(3).forEach { group ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            group.forEach { (label, picture) ->
                Button({ pick(label) }, Modifier.weight(1f), enabled = enabled,
                    colors = ButtonDefaults.buttonColors(containerColor = Lilac),
                    border = BorderStroke(3.dp, Plum), contentPadding = PaddingValues(6.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PlayerPictureArt(picture, 36)
                        Label(label, 17, title = true, lines = 2)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickForFamily(review: DeviceReview, enabled: Boolean, choose: (ImportChoice) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Label("Pick a name for Family", 23, title = true, lines = 2)
    Label("Only the name you pick goes on the board. Names typed on this phone stay here.", 16, lines = 4)
    Label("Picture names", 16)
    val first = listOf(PlayerPicture.Fox, PlayerPicture.Storm, PlayerPicture.Prism)
    val pictures = if (expanded) first + (PlayerPicture.entries - first.toSet()) else first
    Picks(pictures.map { it.sharedName to it }, enabled) { label ->
        choose(ImportChoice(picture = pictures.first { it.sharedName == label }))
    }
    if (!expanded) Action("More picture names", Cream, enabled) { expanded = true }
    if (review.family.isNotEmpty()) {
        Label("Players on the board", 16)
        Picks(review.family.values.map { it.player.display to (it.picture ?: PlayerPicture.fallback(it.player)) },
            enabled) { label -> choose(ImportChoice(boardKey = label.lowercase())) }
    }
}

@Composable
private fun ReviewPlayer(row: ImportRow, review: DeviceReview, choice: ImportChoice, enabled: Boolean,
                         onTextInput: () -> Unit, change: (ImportChoice) -> Unit) {
    val source = row.source
    val child = review.state.pickedNamesOnly
    val match = row.match
    val status = when {
        row.skip != null -> ""
        row.ready -> "Ready"
        child || match != null -> "This phone"
        else -> ""
    }
    Summary(source.name, source.picture, source.best?.score, status)
    when {
        row.skip != null -> Panel(Modifier.fillMaxWidth(), Lilac) {
            Label("Stays on this phone", 23, title = true, lines = 2)
            Label(row.skip, 16, lines = 5)
            if (choice.text != null || choice.picture != null || choice.boardKey != null) {
                Action("Choose another name", Cream, enabled) {
                    change(if (child) ImportChoice() else ImportChoice(text = ""))
                }
            }
        }
        child && !row.ready -> PickForFamily(review, enabled, change)
        match != null && !row.ready -> {
            HorizontalDivider(thickness = 2.dp, color = Plum.copy(alpha = .12f))
            Summary(match.player, match.picture, match.score, "Family board")
            Label("Is this the same player?", 23, title = true, lines = 2)
            val best = listOfNotNull(source.best?.score, match.score).maxOrNull()
            Label(if (best == null) "Combining keeps the board picture."
                else "Combining keeps the higher score ($best) and the board picture.", 16, lines = 4)
            Action("Combine scores", Lilac, enabled) { change(choice.copy(combine = true)) }
            Action("Choose another name", Cream, enabled) { change(ImportChoice(text = "")) }
        }
        !child && (!row.ready || choice.text != null && !choice.combine) -> {
            Label("What name should we use?", 23, title = true, lines = 2)
            Label("Use 2–12 Latin letters, with no spaces.", 16, lines = 3)
            OutlinedTextField(choice.text.orEmpty(), {
                onTextInput()
                change(ImportChoice(text = it))
            }, Modifier.fillMaxWidth(), enabled = enabled, singleLine = true,
                label = { Text("First name or nickname") },
                isError = !choice.text.isNullOrEmpty() && !row.ready,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
        }
        row.destination != null && (child || row.destination.key != source.name.key) -> {
            Label("Family · ${row.destination.display}", 16, lines = 2)
            Action("Choose another name", Cream, enabled) {
                change(if (child) ImportChoice() else ImportChoice(text = ""))
            }
        }
    }
}

@Composable
internal fun DevicePlayerList(model: GameViewModel, review: DeviceReview, onTextInput: () -> Unit) {
    val board = model.board
    var choices by remember(review) { mutableStateOf(emptyMap<String, ImportChoice>()) }
    val rows = review.resolve(choices)
    val ready = rows.filter { it.ready }
    Panel(Modifier.fillMaxWidth()) {
        Label("Bring these players?", 23, title = true, lines = 2)
        Label("Share their names, pictures and best scores with everyone on the board.", 16, lines = 4)
        Label(sharedGear, 16, lines = 4)
    }
    Panel(Modifier.fillMaxWidth()) {
        rows.forEachIndexed { index, row ->
            if (index > 0) HorizontalDivider(thickness = 2.dp, color = Plum.copy(alpha = .12f))
            val sourceKey = row.source.name.key
            key(sourceKey) {
                ReviewPlayer(row, review, choices[sourceKey] ?: ImportChoice(), !board.busy, onTextInput) {
                    choices = choices + (sourceKey to it)
                }
            }
        }
    }
    if (board.message.isNotEmpty()) Label(board.message, 16, Cream, lines = 4)
    val label = when {
        rows.size == 1 -> "Bring this player"
        ready.size == 1 && rows.any { it.skip != null } -> "Bring ${ready.single().destination?.display}"
        else -> "Bring these players"
    }
    Action(label, enabled = !board.busy && ready.isNotEmpty() && rows.all { it.ready || it.skip != null }) {
        board.bring(model, review, choices)
    }
    Action("Not now", Cream, !board.busy) { model.dismissReview() }
}
