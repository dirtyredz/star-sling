package com.dirtyredz.starsling.settings.update

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import com.dirtyredz.starsling.MainActivity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class UpdatePanelTest {
    @get:Rule val ui = createEmptyComposeRule()

    @Test fun installIsAbsentUntilTheLastByteHasBeenVerified() {
        val scope = MainScope()
        val finishStream = CompletableDeferred<Unit>()
        val finishVerification = CompletableDeferred<Unit>()
        var downloads = 0
        var launches = 0
        val bar = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val file = java.io.File.createTempFile("test", ".apk", activity.cacheDir)
                val flow = UpdateFlow(scope, { "v99.0.0" }) { _, report ->
                    downloads++
                    report(Downloading(1, 3))
                    finishStream.await()
                    report(Verifying)
                    finishVerification.await()
                    file
                }
                activity.setContent {
                    Column { UpdatePanel(flow, activity, true) { launches++ } }
                }
            }
            try {
                ui.onNodeWithText("Check for updates").performClick()
                ui.onNodeWithText("Check for updates").assertDoesNotExist()
                ui.onNodeWithText("Install").assertDoesNotExist()
                ui.onNodeWithText("Download").performClick()
                ui.onNodeWithText("Download").assertDoesNotExist()
                ui.onNodeWithText("Install").assertDoesNotExist()
                ui.onNode(bar).assertIsDisplayed()
                finishStream.complete(Unit)
                ui.onNodeWithText("Verifying...").assertExists()
                ui.onNode(bar).assertIsDisplayed()
                ui.onNodeWithText("Install").assertDoesNotExist()
                finishVerification.complete(Unit)
                ui.onNodeWithText("Install").assertIsEnabled()
                ui.onNodeWithText("Check for updates").assertDoesNotExist()
                assertEquals(0, launches)
                ui.onNodeWithText("Install").performClick()
                assertEquals(1, launches)
                assertEquals(1, downloads)
            } finally {
                scope.cancel()
            }
        }
    }
}
