package com.dirtyredz.starsling.accounts

import androidx.compose.runtime.*
import com.dirtyredz.starsling.BuildConfig

/** A signed-in phone is deliberately no exception: only the live answer shows the entry. */
internal fun showAccountEntry(boardMode: Boolean, recoveryHelpOk: Boolean) = !boardMode && recoveryHelpOk

/** Every way into Account & recovery asks this first, on each visit. The wall board never asks. */
@Composable
internal fun rememberAccountEntry(online: Boolean, boardMode: Boolean): Boolean {
    var answered by remember { mutableStateOf(false) }
    LaunchedEffect(online) {
        if (!boardMode) answered = AccountProbe(BuildConfig.SCORE_BASE).available(online)
    }
    return showAccountEntry(boardMode, answered)
}
