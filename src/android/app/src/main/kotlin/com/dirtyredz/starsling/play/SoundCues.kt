package com.dirtyredz.starsling.play

import com.dirtyredz.starsling.game.*
import com.dirtyredz.starsling.session.Screen

enum class Cue { Launch, Pop, Miss, LevelClear, NewBest }

/** The parts of a run that can be heard, compared between frames. */
data class Heard(val stage: Stage, val level: Int, val popped: Int, val missed: Boolean) {
    constructor(run: RunEngine) : this(run.stage, run.level, run.popped, run.missed)
}

fun runCues(before: Heard, after: Heard): List<Cue> = buildList {
    if (before.stage == Stage.Aim && after.stage != Stage.Aim) add(Cue.Launch)
    if (after.level > before.level) add(Cue.LevelClear)
    else if (after.popped > before.popped) add(Cue.Pop)
    if (after.missed && !before.missed) add(Cue.Miss)
}

/** Playback rate for a pop: a little higher for each balloon in the same shot. */
fun popRate(popped: Int) = 1f + .015f * (popped - 1).coerceIn(0, Difficulty.count - 1)

/** Saving follows a run and leads to its results, so the last sound of a shot may finish there. */
fun silences(from: Screen, to: Screen) =
    from == Screen.Results || to == Screen.Names || to == Screen.Levels || to == Screen.Scores

/** Coming back to the results from the leaderboard does not repeat the fanfare. */
fun screenCue(from: Screen, to: Screen, improved: Boolean): Cue? = Cue.NewBest.takeIf {
    improved && to == Screen.Results && from != Screen.Results && from != Screen.Scores
}
