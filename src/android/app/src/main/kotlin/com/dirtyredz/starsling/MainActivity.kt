package com.dirtyredz.starsling

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.dirtyredz.starsling.board.BoardSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var board: BoardSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val session = BoardSession.open(intent.getBooleanExtra(BoardSession.EXTRA_BOARD_MODE, false),
            SystemClock::elapsedRealtime)
        board = session
        if (session != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            lifecycleScope.launch {
                while (session.remainingMs() > 0) delay(session.remainingMs())
                finish()
            }
        }
        setContent { StarSlingApp(exitToBoard = session?.let { ::finish }, onTextInput = ::onUserInteraction) }
    }

    // Android calls this for touches and keys; soft-keyboard typing arrives through onTextInput.
    override fun onUserInteraction() {
        board?.input()
    }
}
