package com.dirtyredz.starsling.scores

import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dirtyredz.starsling.MainActivity
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class PodiumLayoutTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test fun standHeightsFollowRankWithBadgesWrappedNamesAndTies() {
        val scores = listOf(416, 353, 295)
        val original = listOf("Lorelei", "Graeme", "David").mapIndexed { i, name ->
            Best(requireNotNull(PlayerName.parse(name)), scores[i])
        }
        val wrapped = original.take(2) + Best(requireNotNull(PlayerName.parse("MaximilianAlexander")), 295, pending = true)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun measure(rows: List<Best>, current: Best, phone: Boolean, roster: Boolean = false) {
                scenario.onActivity { activity ->
                    activity.setContent {
                        Column(Modifier.width(320.dp).verticalScroll(rememberScrollState())) {
                            PodiumRow(rows, rows, phone, current.player, Sharing.Cached,
                                picture = { PlayerPicture.fallback(it) },
                                play = { Modifier.clickable {} },
                                style = if (roster) PodiumStyle.Picker else PodiumStyle.Standings,
                                pictureAction = if (roster) { _ -> Spacer(Modifier.size(48.dp)) } else null)
                        }
                    }
                }
                if (!roster) {
                    val selected = ui.onNodeWithText(current.player.display).assert(hasText("YOU"))
                    if (current.pending) selected.assert(hasText(current.pendingLabel))
                }
                val stands = rows.map { ui.onNodeWithText(it.player.display).getUnclippedBoundsInRoot() }
                for (i in 1..2) {
                    val higher = stands[i - 1]
                    val lower = stands[i]
                    val tied = rows[i - 1].score == rows[i].score
                    check(higher.bottom == lower.bottom &&
                        (if (tied) higher.top == lower.top else lower.top - higher.top >= 32.dp)) {
                        "phone=$phone roster=$roster current=${current.player.display} rows=$rows stands=$stands"
                    }
                }
            }
            for (phone in listOf(true, false)) {
                for (current in original.reversed()) measure(original, current, phone)
                measure(wrapped, wrapped.last(), phone)
                measure(wrapped.map { it.copy(score = 416) }, wrapped.last(), phone)
            }
            measure(wrapped, wrapped.last(), phone = false, roster = true)
            measure(wrapped.map { it.copy(score = 416) }, wrapped.last(), phone = false, roster = true)
        }
    }
}
