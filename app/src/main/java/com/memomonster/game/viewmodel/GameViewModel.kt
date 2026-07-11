package com.memomonster.game.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memomonster.game.audio.MusicManager
import com.memomonster.game.audio.SoundManager
import com.memomonster.game.data.GameRepository
import com.memomonster.game.feedback.HapticManager
import com.memomonster.game.model.Card
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameSettings
import com.memomonster.game.model.GameState
import com.memomonster.game.model.Highscore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Sichtbarer Bildschirm – in der VM gehalten, damit er Rotation übersteht. */
enum class Screen { START, GAME, WIN, SETTINGS }

/**
 * Steuert eine Memory-Partie sowie Navigation, Timer, Einstellungen und Bestwerte.
 * Karten mischen, Aufdecken, Paare prüfen, Züge/Zeit zählen, Gewinn erkennen,
 * Sterne bewerten, Highscores persistieren und passende Effekte abspielen.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)
    private val musicManager = MusicManager(application.applicationContext)
    private val hapticManager = HapticManager(application.applicationContext)

    var state by mutableStateOf(GameState())
        private set

    var screen by mutableStateOf(Screen.START)
        private set

    var settings by mutableStateOf(GameSettings())
        private set

    var highscores by mutableStateOf<Map<Difficulty, Highscore>>(emptyMap())
        private set

    // Anzahl der insgesamt verfügbaren Monstermotive.
    private val totalMonsters = 10

    // Dauer der Anfangsvorschau in Millisekunden.
    private val previewMillis = 1500L

    private var firstFlippedId: Int? = null
    private var busy = false
    private var appInForeground = true

    private var evaluationJob: Job? = null
    private var previewJob: Job? = null
    private var timerJob: Job? = null

    init {
        // Einstellungen beobachten und an die Manager weiterreichen.
        viewModelScope.launch {
            repository.settingsFlow.collect { s ->
                settings = s
                soundManager.enabled = s.soundEnabled
                hapticManager.enabled = s.hapticsEnabled
                musicManager.setEnabled(s.musicEnabled)
            }
        }
        // Bestwerte beobachten.
        viewModelScope.launch {
            repository.highscoresFlow.collect { highscores = it }
        }
    }

    // --- Navigation ----------------------------------------------------------

    fun startGame(difficulty: Difficulty) {
        newGame(difficulty)
        screen = Screen.GAME
    }

    fun playAgain() {
        newGame(state.difficulty)
        screen = Screen.GAME
    }

    fun goToStart() {
        cancelJobs()
        screen = Screen.START
    }

    fun openSettings() {
        screen = Screen.SETTINGS
    }

    // --- Spielaufbau ---------------------------------------------------------

    /** Startet eine neue Partie: mischen, kurz alle Karten zeigen, dann Timer starten. */
    private fun newGame(difficulty: Difficulty) {
        cancelJobs()
        firstFlippedId = null
        busy = false

        val pairs = difficulty.pairCount
        val monsters = (0 until totalMonsters).shuffled().take(pairs)
        val cards = monsters
            .flatMap { monsterId -> listOf(monsterId, monsterId) }
            .shuffled()
            // Während der Vorschau liegen alle Karten offen.
            .mapIndexed { index, monsterId -> Card(id = index, monsterId = monsterId, isFaceUp = true) }

        state = GameState(cards = cards, difficulty = difficulty, isPreviewing = true)

        previewJob = viewModelScope.launch {
            delay(previewMillis)
            state = state.copy(
                cards = state.cards.map { it.copy(isFaceUp = false) },
                isPreviewing = false,
            )
            startTimer()
        }
    }

    // --- Timer ---------------------------------------------------------------

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val s = state
                val running = screen == Screen.GAME && !s.isPaused &&
                    !s.isWon && !s.isPreviewing && appInForeground
                if (running) {
                    state = s.copy(elapsedSeconds = s.elapsedSeconds + 1)
                }
            }
        }
    }

    fun togglePause() {
        if (state.isPreviewing || state.isWon) return
        state = state.copy(isPaused = !state.isPaused)
    }

    // --- Spielzüge -----------------------------------------------------------

    fun onCardClicked(cardId: Int) {
        if (busy || state.isPreviewing || state.isPaused) return

        val card = state.cards.firstOrNull { it.id == cardId } ?: return
        if (card.isFaceUp || card.isMatched) return

        soundManager.playFlip()
        flip(cardId, faceUp = true)

        val first = firstFlippedId
        if (first == null) {
            firstFlippedId = cardId
        } else {
            state = state.copy(moves = state.moves + 1)
            evaluatePair(first, cardId)
            firstFlippedId = null
        }
    }

    private fun evaluatePair(firstId: Int, secondId: Int) {
        val first = state.cards.first { it.id == firstId }
        val second = state.cards.first { it.id == secondId }

        if (first.monsterId == second.monsterId) {
            state = state.copy(
                cards = state.cards.map { c ->
                    if (c.id == firstId || c.id == secondId) c.copy(isMatched = true) else c
                }
            )
            soundManager.playMatch()
            hapticManager.tick()
            checkWin()
        } else {
            busy = true
            evaluationJob = viewModelScope.launch {
                delay(900)
                flip(firstId, faceUp = false)
                flip(secondId, faceUp = false)
                busy = false
            }
        }
    }

    private fun flip(cardId: Int, faceUp: Boolean) {
        state = state.copy(
            cards = state.cards.map { c ->
                if (c.id == cardId) c.copy(isFaceUp = faceUp) else c
            }
        )
    }

    private fun checkWin() {
        if (state.cards.isEmpty() || !state.cards.all { it.isMatched }) return

        timerJob?.cancel()
        val difficulty = state.difficulty
        val moves = state.moves
        val seconds = state.elapsedSeconds
        val stars = difficulty.starsForMoves(moves)

        soundManager.playWin()

        viewModelScope.launch {
            val isRecord = repository.submitResult(difficulty, moves, seconds, stars)
            state = state.copy(isWon = true, starsEarned = stars, isNewRecord = isRecord)
            screen = Screen.WIN
        }
    }

    // --- Einstellungen -------------------------------------------------------

    fun toggleSound() = viewModelScope.launch { repository.setSoundEnabled(!settings.soundEnabled) }
    fun toggleMusic() = viewModelScope.launch { repository.setMusicEnabled(!settings.musicEnabled) }
    fun toggleHaptics() = viewModelScope.launch { repository.setHapticsEnabled(!settings.hapticsEnabled) }

    // --- Lebenszyklus --------------------------------------------------------

    fun onAppStarted() {
        appInForeground = true
        musicManager.setForeground(true)
    }

    fun onAppStopped() {
        appInForeground = false
        musicManager.setForeground(false)
    }

    private fun cancelJobs() {
        evaluationJob?.cancel()
        previewJob?.cancel()
        timerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelJobs()
        soundManager.release()
        musicManager.release()
    }
}
