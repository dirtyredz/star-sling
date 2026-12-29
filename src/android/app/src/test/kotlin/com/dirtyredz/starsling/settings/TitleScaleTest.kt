package com.dirtyredz.starsling.settings

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class TitleScaleTest {
    @Test fun scoresAndResultsUseTheGoldOutlinedMenuTitle() {
        val root = File("src/main/kotlin/com/dirtyredz/starsling")
        val header = root.resolve("settings/TitledMenu.kt").readText()
        val results = root.resolve("gameplay/results/ResultScreen.kt").readText()
        assertTrue(header.contains("MenuTitle(title, oneLineSize(title, size.sp, constraints.maxWidth))"))
        assertTrue(results.contains("MenuTitle(\"Game complete!\", (36 * LocalZoom.current).sp)"))
        assertTrue(header.contains("Text(title, color = Gold, style = style)"))
    }

    @Test fun onlyASlightlyLongTitleShrinksOntoOneLine() {
        assertEquals(1f, titleScale(300, 408), 0f)
        assertEquals(.8f, titleScale(510, 408), 0f)
        assertEquals(1f, titleScale(800, 408), 0f)
    }
}
