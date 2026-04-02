package com.example.boxinbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.example.boxinbox.ui.GameScreen
import com.example.boxinbox.ui.MenuScreen
import com.example.boxinbox.ui.them.UltimateTTTTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UltimateTTTTheme {
                val state by viewModel.state.collectAsState()
                var inGame by remember { mutableStateOf(false) }

                if (!inGame) {
                    MenuScreen(onStartGame = { vsAI ->
                        viewModel.startGame(vsAI)
                        inGame = true
                    })
                } else {
                    GameScreen(
                        state = state,
                        onMove = { b, c -> viewModel.onUserMove(b, c) },
                        onSelectBoard = { viewModel.selectBoard(it) },
                        onRestart = { viewModel.reset() },
                        onMenu = { inGame = false }
                    )
                }
            }
        }
    }
}
