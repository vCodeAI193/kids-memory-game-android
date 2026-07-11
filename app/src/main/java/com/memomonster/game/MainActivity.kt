package com.memomonster.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.memomonster.game.model.Difficulty
import com.memomonster.game.ui.screens.GameScreen
import com.memomonster.game.ui.screens.StartScreen
import com.memomonster.game.ui.screens.WinScreen
import com.memomonster.game.ui.theme.MemoMonsterTheme
import com.memomonster.game.viewmodel.GameViewModel

private enum class Screen { START, GAME, WIN }

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemoMonsterTheme {
                val windowSizeClass = calculateWindowSizeClass(this)
                MemoMonsterApp(windowSizeClass)
            }
        }
    }
}

@Composable
private fun MemoMonsterApp(
    windowSizeClass: WindowSizeClass,
    viewModel: GameViewModel = viewModel(),
) {
    var screen by remember { mutableStateOf(Screen.START) }
    val state = viewModel.state

    // Wechselt automatisch zum Gewinnbildschirm, sobald alle Paare gefunden sind.
    LaunchedEffect(state.isWon) {
        if (state.isWon) {
            screen = Screen.WIN
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (screen) {
            Screen.START -> StartScreen(
                onStart = { difficulty: Difficulty ->
                    viewModel.newGame(difficulty)
                    screen = Screen.GAME
                },
                modifier = contentModifier,
            )

            Screen.GAME -> GameScreen(
                state = state,
                windowSizeClass = windowSizeClass,
                onCardClick = viewModel::onCardClicked,
                onHome = { screen = Screen.START },
                modifier = contentModifier,
            )

            Screen.WIN -> WinScreen(
                onPlayAgain = {
                    viewModel.newGame()
                    screen = Screen.GAME
                },
                onHome = { screen = Screen.START },
                modifier = contentModifier,
            )
        }
    }
}
