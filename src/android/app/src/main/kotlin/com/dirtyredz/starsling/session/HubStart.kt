package com.dirtyredz.starsling.session

/**
 * The level hub Play starts, or null to show the picker. A pick above what is unlocked now is ignored:
 * it is remembered for the process, which can outlive the history that opened it.
 */
internal fun hubStartLevel(chosen: Int?, highest: Int): Int? =
    chosen?.takeIf { it <= highest } ?: if (highest > 1) null else 1
