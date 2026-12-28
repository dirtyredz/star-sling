package com.dirtyredz.starsling

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.dirtyredz.starsling.board.BoardSession
import com.dirtyredz.starsling.session.GameViewModel
import com.dirtyredz.starsling.session.StarSlingApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var board: BoardSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val session = BoardSession.open(intent.getBooleanExtra(BoardSession.EXTRA_BOARD_MODE, false),
            savedInstanceState?.takeIf { it.containsKey(LAST_INPUT) }?.getLong(LAST_INPUT), SystemClock::elapsedRealtime)
        board = session
        if (session != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            lifecycleScope.launch {
                while (session.remainingMs() > 0) delay(session.remainingMs())
                finish()
            }
        } else {
            val model = ViewModelProvider(this)[GameViewModel::class.java]
            model.phoneLaunch()
            if (savedInstanceState != null) {
                val updates = (application as StarSlingApplication).updates
                model.settings = updates.restoreSettings(model.settings, model.screen)
            }
        }
        setContent { StarSlingApp(exitToBoard = session?.let { ::finish }, onTextInput = ::onUserInteraction) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        board?.let { outState.putLong(LAST_INPUT, it.lastInput) }
    }

    // Android calls this for touches and keys; soft-keyboard typing arrives through onTextInput.
    override fun onUserInteraction() {
        board?.input()
    }

    private companion object {
        const val LAST_INPUT = "boardLastInput"
    }
}
