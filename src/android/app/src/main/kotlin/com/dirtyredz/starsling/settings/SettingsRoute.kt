package com.dirtyredz.starsling.settings

import com.dirtyredz.starsling.session.Screen

enum class BackTarget { Board, Settings, Game }

enum class SettingsRoute {
    Closed, Settings, HowToPlay, Account;

    val covered get() = this != Closed
    fun open() = if (covered) this else Settings
    fun back() = if (this == HowToPlay || this == Account) Settings else Closed
    fun forWindow(board: Boolean, configured: Boolean) =
        if (this == Account && (board || !configured)) Settings else this
    fun systemBack(board: Boolean) = when {
        board -> BackTarget.Board
        covered -> BackTarget.Settings
        else -> BackTarget.Game
    }

    fun canInstall(screen: Screen) = this == Settings && screen != Screen.Playing && screen != Screen.Saving
}
