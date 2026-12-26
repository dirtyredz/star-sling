package com.dirtyredz.starsling.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dirtyredz.starsling.*
import com.dirtyredz.starsling.play.Scene
import com.dirtyredz.starsling.play.Sky

private val Scene.label get() = when (this) {
    Scene.SunsetClouds -> "Sunset Clouds"
    Scene.GlacierLake -> "Glacier Lake"
    Scene.PeachCanyon -> "Peach Canyon"
    Scene.CrystalOrbit -> "Crystal Orbit"
    Scene.AuroraPines -> "Aurora Pines"
    Scene.MidnightCity -> "Midnight City"
}

@Composable
internal fun BackgroundPicker(player: String, selected: Scene, choose: (Scene) -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Panel(Modifier.fillMaxWidth().selectableGroup(), gap = 10.dp) {
        Label("Background for $player", 21, title = true, lines = Int.MAX_VALUE)
        Scene.entries.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { scene ->
                    val active = scene == selected
                    Column(Modifier.weight(1f).fillMaxHeight().clip(shape)
                        .background(if (active) Gold else Cream)
                        .border(if (active) 3.dp else 1.dp, Plum, shape)
                        .selectable(active, role = Role.RadioButton) { choose(scene) }
                        .padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth().aspectRatio(1.25f).clip(RoundedCornerShape(8.dp))) {
                            Sky(scene)
                        }
                        Label(scene.label, 16, lines = Int.MAX_VALUE)
                        Label(when {
                            active -> "\u2713 Selected"
                            scene == Scene.SunsetClouds -> "Default"
                            else -> "Free for now"
                        }, 14, lines = Int.MAX_VALUE)
                    }
                }
            }
        }
    }
}
