package com.dirtyredz.starsling.gameplay.play.audio

import com.dirtyredz.starsling.gameplay.game.*
import com.dirtyredz.starsling.session.Screen

enum class Cue { Launch, Pop, Miss, LevelClear, NewBest }

/** The parts of a run that can be heard, compared between frames. */
data class Heard(val stage: Stage, val level: Int, val popped: Int, val missed: Boolean) {
    constructor(run: RunEngine) : this(run.stage, run.level, run.popped, run.missed)
}

data class Sound(val cue: Cue, val rate: Float = 1f)

/** One pop for every balloon crossed since the last frame, so a fast arrow drops none. */
fun runCues(before: Heard, after: Heard): List<Sound> = buildList {
    if (before.stage == Stage.Aim && after.stage != Stage.Aim) add(Sound(Cue.Launch))
    val cleared = after.level > before.level
    val popped = if (cleared) Difficulty.count else after.popped
    for (balloon in before.popped + 1..popped) add(Sound(Cue.Pop, popRate(balloon)))
    if (cleared) add(Sound(Cue.LevelClear))
    if (after.missed && !before.missed) add(Sound(Cue.Miss))
}

/** Playback rate for a pop: a little higher for each balloon in the same shot. */
fun popRate(popped: Int) = 1f + .015f * (popped - 1).coerceIn(0, Difficulty.count - 1)

/** Saving follows a run and leads to its results, so the last sound of a shot may finish there. */
fun silences(from: Screen, to: Screen) =
    from == Screen.Results || to == Screen.Names || to == Screen.Levels || to == Screen.Scores || to == Screen.Error

/** Coming back to the results from the leaderboard does not repeat the fanfare. */
fun screenCue(from: Screen, to: Screen, improved: Boolean): Cue? = Cue.NewBest.takeIf {
    improved && to == Screen.Results && from != Screen.Results && from != Screen.Scores
}
