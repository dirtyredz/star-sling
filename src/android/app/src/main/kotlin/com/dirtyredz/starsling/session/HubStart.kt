package com.dirtyredz.starsling.session

/** The level hub Play starts, or null to show the picker. */
internal fun hubStartLevel(chosen: Int?, highest: Int): Int? = chosen ?: if (highest > 1) null else 1
