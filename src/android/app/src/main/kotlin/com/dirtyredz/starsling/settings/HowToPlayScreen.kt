package com.dirtyredz.starsling.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.R

private data class Step(val title: String, val instruction: String, val description: String,
                        val phone: Int, val board: Int)

private val steps = listOf(
    Step("Watch the swing", "Wait until the sling points straight up. Tap to launch. You get one shot per level.",
        "The sling pointing up at the stack of balloons", R.drawable.howto_phone_aim, R.drawable.howto_board_aim),
    Step("Pop all 30", "The arrow pops every balloon it touches. Clear all 30 and the next level swings faster.",
        "The arrow popping balloons in flight", R.drawable.howto_phone_flight, R.drawable.howto_board_flight),
    Step("Beat your best", "Miss a balloon and your turn ends. Every pop counts, even on your last shot.",
        "Game complete showing the total and personal best", R.drawable.howto_phone_result, R.drawable.howto_board_result)
)

@Composable
fun HowToPlayScreen(board: Boolean) {
    val zoom = LocalZoom.current
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val across = board && maxWidth >= (820 * zoom).dp
        Column(Modifier.widthIn(max = (if (across) 1100 else 480).dp * zoom).fillMaxWidth()
            .verticalScroll(rememberScrollState()).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Label("How to play", 32, Gold, true)
            if (across) {
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    steps.forEachIndexed { i, step ->
                        GuideCard(i, step, true, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            } else {
                steps.forEachIndexed { i, step -> GuideCard(i, step, board, Modifier.fillMaxWidth()) }
            }
            Panel(Modifier.fillMaxWidth(), Gold) {
                Label("Start on any level you’ve reached. Earlier levels still count toward your score.", 16, lines = 8)
            }
        }
    }
}

@Composable
private fun GuideCard(index: Int, step: Step, board: Boolean, modifier: Modifier) {
    val zoom = LocalZoom.current
    val image = painterResource(if (board) step.board else step.phone)
    Panel(modifier) {
        if (board) Image(image, step.description, Modifier.fillMaxWidth().aspectRatio(1.875f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (!board) Image(image, step.description,
                Modifier.fillMaxWidth(.24f).aspectRatio(image.intrinsicSize.width / image.intrinsicSize.height))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size((32 * zoom).dp).background(Gold, CircleShape).border(2.dp, Plum, CircleShape),
                        contentAlignment = Alignment.Center) { Label((index + 1).toString(), 16) }
                    Text(step.title, color = Plum, fontSize = (19 * zoom).sp, lineHeight = (22 * zoom).sp,
                        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
                }
                Text(step.instruction, color = Plum, fontSize = (16 * zoom).sp, lineHeight = (21 * zoom).sp)
            }
        }
    }
}
