package com.dirtyredz.starsling.settings

import com.dirtyredz.starsling.session.Screen

enum class BackTarget { Board, Settings, Game }

enum class SettingsRoute {
    Closed, Settings, HowToPlay;

    val covered get() = this != Closed
    fun open() = if (covered) this else Settings
    fun back() = if (this == HowToPlay) Settings else Closed
    fun systemBack(board: Boolean) = when {
        board -> BackTarget.Board
        covered -> BackTarget.Settings
        else -> BackTarget.Game
    }

    fun canInstall(screen: Screen) = this == Settings && screen != Screen.Playing && screen != Screen.Saving
}
