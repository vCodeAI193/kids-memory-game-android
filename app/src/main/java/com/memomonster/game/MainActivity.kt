package com.memomonster.game

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.ui.screens.CollectionScreen
import com.memomonster.game.ui.screens.EditorScreen
import com.memomonster.game.ui.screens.GameScreen
import com.memomonster.game.ui.screens.SettingsScreen
import com.memomonster.game.ui.screens.StartScreen
import com.memomonster.game.ui.screens.TrophyScreen
import com.memomonster.game.ui.screens.WinScreen
import com.memomonster.game.ui.theme.LocalHighContrast
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.MemoMonsterTheme
import com.memomonster.game.viewmodel.GameViewModel
import com.memomonster.game.viewmodel.Screen
import java.util.Locale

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
    val state = viewModel.state

    // System-Zurück: nie die App mitten im Spiel beenden. Im Spiel pausiert die
    // erste Geste (bzw. schließt das Tutorial), erst danach geht es zum Start;
    // Unterseiten führen zurück zum Start. Auf dem StartScreen bleibt das
    // Standardverhalten (App verlassen) erhalten.
    BackHandler(enabled = viewModel.screen != Screen.START) {
        when {
            // Die Werkstatt gehört zum Album, also dorthin zurück.
            viewModel.screen == Screen.EDITOR -> viewModel.openCollection()
            viewModel.screen != Screen.GAME -> viewModel.goToStart()
            viewModel.showTutorial -> viewModel.dismissTutorial()
            !state.isPaused -> viewModel.togglePause()
            else -> viewModel.goToStart()
        }
    }

    // App-Lebenszyklus an die VM melden (Musik pausieren, Timer im Hintergrund stoppen).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onAppStarted()
                Lifecycle.Event.ON_STOP -> viewModel.onAppStopped()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Barrierefreiheits-Schalter und Spielsprache gelten für den ganzen Baum.
    CompositionLocalProvider(
        LocalReducedMotion provides viewModel.settings.reducedMotion,
        LocalHighContrast provides viewModel.settings.highContrast,
    ) {
        WithLanguage(viewModel.settings.language) {
            AppContent(viewModel = viewModel, windowSizeClass = windowSizeClass)
        }
    }
}

/**
 * Stellt die gewählte Spielsprache bereit, ohne die Systemsprache zu ändern:
 * Ein lokalisierter Context wird über [LocalContext] hereingereicht, sodass
 * `stringResource` die passenden Texte findet. Leere Angabe = Systemsprache.
 */
@Composable
private fun WithLanguage(language: String, content: @Composable () -> Unit) {
    if (language.isBlank()) {
        content()
        return
    }
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val localizedContext = remember(language, configuration) {
        val localizedConfiguration = Configuration(configuration)
        localizedConfiguration.setLocale(Locale(language))
        context.createConfigurationContext(localizedConfiguration)
    }
    CompositionLocalProvider(LocalContext provides localizedContext) { content() }
}

@Composable
private fun AppContent(viewModel: GameViewModel, windowSizeClass: WindowSizeClass) {
    val state = viewModel.state

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (viewModel.screen) {
            Screen.START -> StartScreen(
                onStart = viewModel::startGame,
                highscores = viewModel.highscores,
                onOpenSettings = viewModel::openSettings,
                onOpenCollection = viewModel::openCollection,
                onOpenTrophies = viewModel::openTrophies,
                modifier = contentModifier,
                onPokeMonster = viewModel::pokeMonster,
                playerAvatars = viewModel.playerAvatars,
                onCycleAvatar = viewModel::cyclePlayerAvatar,
                totalStars = viewModel.stats.totalStars,
                dailyTask = viewModel.dailyTask,
                dailyProgress = viewModel.dailyProgress,
                dailyDone = viewModel.dailyTaskDone,
            )

            Screen.GAME -> GameScreen(
                state = state,
                windowSizeClass = windowSizeClass,
                onCardClick = viewModel::onCardClicked,
                onTogglePause = viewModel::togglePause,
                onHome = viewModel::goToStart,
                modifier = contentModifier,
                theme = viewModel.selectedTheme,
                showTutorial = viewModel.showTutorial,
                onDismissTutorial = viewModel::dismissTutorial,
                customSpec = viewModel.customSpec,
                onUseLupe = viewModel::useLupe,
                onUseBlitz = viewModel::useBlitz,
                tableMode = viewModel.settings.tableModeEnabled,
                onUseWirbel = viewModel::useWirbel,
                onShake = viewModel::onShakeDetected,
            )

            Screen.WIN -> WinScreen(
                stars = state.starsEarned,
                moves = state.moves,
                elapsedSeconds = state.elapsedSeconds,
                isNewRecord = state.isNewRecord,
                playerCount = state.playerCount,
                playerScores = state.playerScores,
                newlyUnlocked = state.newlyUnlocked,
                onPlayAgain = viewModel::playAgain,
                onHome = viewModel::goToStart,
                modifier = contentModifier,
                paradeMonsters = state.cards.map { it.monsterId }.distinct().sortedBy { it != CUSTOM_MONSTER_ID },
                customSpec = viewModel.customSpec,
                playerAvatars = state.playerAvatars,
                showSleepHint = viewModel.showSleepHint,
                onDismissSleepHint = viewModel::dismissSleepHint,
                coop = state.coop,
            )

            Screen.SETTINGS -> SettingsScreen(
                settings = viewModel.settings,
                selectedTheme = viewModel.selectedTheme,
                gamesWon = viewModel.stats.gamesWon,
                onSelectTheme = viewModel::selectCardTheme,
                onToggleSound = viewModel::toggleSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleHaptics = viewModel::toggleHaptics,
                onResetProgress = viewModel::resetProgress,
                onBack = viewModel::goToStart,
                modifier = contentModifier,
                onToggleSleepReminder = viewModel::toggleSleepReminder,
                onToggleTableMode = viewModel::toggleTableMode,
                onToggleReducedMotion = viewModel::toggleReducedMotion,
                onToggleHighContrast = viewModel::toggleHighContrast,
                onToggleParentLock = viewModel::toggleParentLock,
                onSelectLanguage = viewModel::selectLanguage,
            )

            Screen.COLLECTION -> CollectionScreen(
                unlocked = viewModel.unlockedMonsters,
                totalMonsters = viewModel.totalMonsters,
                onBack = viewModel::goToStart,
                modifier = contentModifier,
                customSpec = viewModel.customSpec,
                onOpenEditor = viewModel::openEditor,
                onMonsterTap = viewModel::pokeMonster,
                findCounts = viewModel.findCounts,
                favoriteMonster = viewModel.favoriteMonster,
                onToggleFavorite = viewModel::toggleFavoriteMonster,
            )

            Screen.EDITOR -> EditorScreen(
                initialSpec = viewModel.customSpec,
                onSave = viewModel::saveCustomMonster,
                onBack = viewModel::openCollection,
                modifier = contentModifier,
            )

            Screen.TROPHIES -> TrophyScreen(
                stats = viewModel.stats,
                unlockedMonsterCount = viewModel.unlockedMonsters.size,
                totalMonsters = viewModel.totalMonsters,
                highscores = viewModel.highscores,
                onBack = viewModel::goToStart,
                modifier = contentModifier,
                stickers = viewModel.stickers,
            )
        }
    }
}
