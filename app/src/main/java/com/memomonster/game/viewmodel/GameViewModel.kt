package com.memomonster.game.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.memomonster.game.audio.MusicManager
import com.memomonster.game.audio.SoundManager
import com.memomonster.game.data.GameRepository
import com.memomonster.game.feedback.HapticManager
import com.memomonster.game.model.Card
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameSettings
import com.memomonster.game.model.GameState
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Sichtbarer Bildschirm – in der VM gehalten, damit er Rotation übersteht. */
enum class Screen { START, GAME, WIN, SETTINGS, COLLECTION, TROPHIES }

/**
 * Steuert eine Memory-Partie sowie Navigation, Timer, Einstellungen, Bestwerte
 * und das Sammelalbum. Unterstützt 1–2 Spieler (Pass-and-Play), Treffer-Serien
 * und stellt eine laufende Partie nach Prozess-Tod über [SavedStateHandle]
 * pausiert wieder her.
 */
class GameViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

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

    var unlockedMonsters by mutableStateOf<Set<Int>>(emptySet())
        private set

    var stats by mutableStateOf(GameStats())
        private set

    var selectedTheme by mutableStateOf(0)
        private set

    // Vorbelegt mit true, damit das Tutorial nicht kurz aufblitzt,
    // bevor der persistierte Wert geladen ist.
    private var tutorialSeen by mutableStateOf(true)

    /** Tutorial nur im Spiel und nur, solange es noch nie geschlossen wurde. */
    val showTutorial: Boolean
        get() = screen == Screen.GAME && !tutorialSeen

    // Anzahl der insgesamt verfügbaren Monstermotive (= Umfang des Sammelalbums).
    val totalMonsters = 16

    // Dauer der Anfangsvorschau in Millisekunden.
    private val previewMillis = 1500L

    private var firstFlippedId: Int? = null
    private var busy = false
    private var appInForeground = true

    private var evaluationJob: Job? = null
    private var previewJob: Job? = null
    private var timerJob: Job? = null

    init {
        restoreFromHandle()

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
        // Sammelalbum beobachten.
        viewModelScope.launch {
            repository.unlockedMonstersFlow.collect { unlockedMonsters = it }
        }
        // Statistiken beobachten.
        viewModelScope.launch {
            repository.statsFlow.collect { stats = it }
        }
        // Gewähltes Kartenrücken-Theme beobachten.
        viewModelScope.launch {
            repository.selectedThemeFlow.collect { selectedTheme = it }
        }
        // Tutorial-Status beobachten.
        viewModelScope.launch {
            repository.tutorialSeenFlow.collect { tutorialSeen = it }
        }
    }

    // --- Zustands-/Navigations-Helfer (persistieren in den SavedStateHandle) --

    private fun updateState(newState: GameState) {
        state = newState
        persist()
    }

    private fun navigate(target: Screen) {
        screen = target
        persist()
    }

    // --- Navigation ----------------------------------------------------------

    fun startGame(difficulty: Difficulty, playerCount: Int = 1) {
        newGame(difficulty, playerCount)
        navigate(Screen.GAME)
    }

    fun playAgain() {
        newGame(state.difficulty, state.playerCount)
        navigate(Screen.GAME)
    }

    fun goToStart() {
        cancelJobs()
        navigate(Screen.START)
    }

    fun openSettings() = navigate(Screen.SETTINGS)

    fun openCollection() = navigate(Screen.COLLECTION)

    fun openTrophies() = navigate(Screen.TROPHIES)

    // --- Spielaufbau ---------------------------------------------------------

    /** Startet eine neue Partie: mischen, kurz alle Karten zeigen, dann Timer starten. */
    private fun newGame(difficulty: Difficulty, playerCount: Int) {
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

        updateState(
            GameState(
                cards = cards,
                difficulty = difficulty,
                isPreviewing = true,
                playerCount = playerCount.coerceIn(1, 2),
            )
        )

        viewModelScope.launch { repository.recordGameStarted() }

        previewJob = viewModelScope.launch {
            delay(previewMillis)
            updateState(
                state.copy(
                    cards = state.cards.map { it.copy(isFaceUp = false) },
                    isPreviewing = false,
                )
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
                    !s.isWon && !s.isPreviewing && appInForeground && !showTutorial
                if (running) {
                    updateState(s.copy(elapsedSeconds = s.elapsedSeconds + 1))
                }
            }
        }
    }

    fun togglePause() {
        if (state.isPreviewing || state.isWon) return
        updateState(state.copy(isPaused = !state.isPaused))
    }

    // --- Spielzüge -----------------------------------------------------------

    fun onCardClicked(cardId: Int) {
        if (busy || state.isPreviewing || state.isPaused || showTutorial) return

        val card = state.cards.firstOrNull { it.id == cardId } ?: return
        if (card.isFaceUp || card.isMatched) return

        // Jedes Monster hat seine eigene „Stimme" beim Aufdecken.
        soundManager.playVoice(card.monsterId)
        flip(cardId, faceUp = true)

        val first = firstFlippedId
        if (first == null) {
            firstFlippedId = cardId
        } else {
            updateState(state.copy(moves = state.moves + 1))
            evaluatePair(first, cardId)
            firstFlippedId = null
        }
    }

    private fun evaluatePair(firstId: Int, secondId: Int) {
        val first = state.cards.first { it.id == firstId }
        val second = state.cards.first { it.id == secondId }

        if (first.monsterId == second.monsterId) {
            // Treffer: Karten fixieren, Serie und Spieler-Score erhöhen.
            val newStreak = state.streak + 1
            val scores = state.playerScores.toMutableList().also {
                it[state.currentPlayer] = it[state.currentPlayer] + 1
            }
            updateState(
                state.copy(
                    cards = state.cards.map { c ->
                        if (c.id == firstId || c.id == secondId) c.copy(isMatched = true) else c
                    },
                    streak = newStreak,
                    playerScores = scores,
                    // Ab zwei Treffern in Folge gibt es einen Mini-Konfetti-Burst.
                    celebrations = if (newStreak >= 2) state.celebrations + 1 else state.celebrations,
                )
            )
            // Tonhöhe steigt mit der Serie (gedeckelt), als hörbare Belohnung.
            val rate = (1f + 0.12f * (newStreak - 1)).coerceAtMost(1.5f)
            soundManager.playMatch(rate)
            hapticManager.tick()
            checkWin()
        } else {
            // Fehlversuch: wackeln, sanfter Ton, Serie zurücksetzen,
            // dann zurückdrehen und ggf. Spieler wechseln.
            busy = true
            soundManager.playFail()
            updateState(state.copy(streak = 0, shakingIds = setOf(firstId, secondId)))
            evaluationJob = viewModelScope.launch {
                delay(400)
                updateState(state.copy(shakingIds = emptySet()))
                delay(500)
                flip(firstId, faceUp = false)
                flip(secondId, faceUp = false)
                if (state.playerCount == 2) {
                    updateState(state.copy(currentPlayer = 1 - state.currentPlayer))
                }
                busy = false
            }
        }
    }

    private fun flip(cardId: Int, faceUp: Boolean) {
        updateState(
            state.copy(
                cards = state.cards.map { c ->
                    if (c.id == cardId) c.copy(isFaceUp = faceUp) else c
                }
            )
        )
    }

    private fun checkWin() {
        if (state.cards.isEmpty() || !state.cards.all { it.isMatched }) return

        timerJob?.cancel()
        val s = state
        val gameMonsters = s.cards.map { it.monsterId }.toSet()
        val newly = gameMonsters - unlockedMonsters

        soundManager.playWin()

        viewModelScope.launch {
            repository.unlockMonsters(gameMonsters)
            if (s.playerCount == 1) {
                val stars = s.difficulty.starsForMoves(s.moves)
                val isRecord = repository.submitResult(s.difficulty, s.moves, s.elapsedSeconds, stars)
                repository.recordWin(s.difficulty, s.playerCount, s.elapsedSeconds, stars)
                updateState(
                    state.copy(isWon = true, starsEarned = stars, isNewRecord = isRecord, newlyUnlocked = newly)
                )
            } else {
                // Im 2-Spieler-Modus gibt es keine Rekorde/Sterne, nur den Endstand.
                repository.recordWin(s.difficulty, s.playerCount, s.elapsedSeconds, stars = 0)
                updateState(state.copy(isWon = true, newlyUnlocked = newly))
            }
            navigate(Screen.WIN)
        }
    }

    // --- Einstellungen -------------------------------------------------------

    fun toggleSound() = viewModelScope.launch { repository.setSoundEnabled(!settings.soundEnabled) }
    fun toggleMusic() = viewModelScope.launch { repository.setMusicEnabled(!settings.musicEnabled) }
    fun toggleHaptics() = viewModelScope.launch { repository.setHapticsEnabled(!settings.hapticsEnabled) }
    fun selectCardTheme(theme: Int) = viewModelScope.launch { repository.setCardTheme(theme) }

    // --- Tutorial --------------------------------------------------------------

    fun dismissTutorial() = viewModelScope.launch { repository.setTutorialSeen() }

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

    // --- Prozess-Tod-Wiederherstellung ---------------------------------------

    /**
     * Schreibt den relevanten Zustand kompakt (nur Bundle-fähige Primitive)
     * in den [SavedStateHandle]. Transiente Felder (Wackeln, Konfetti-Zähler,
     * neu freigeschaltete Monster) werden bewusst nicht gesichert.
     */
    private fun persist() {
        val s = state
        savedStateHandle[KEY_SCREEN] = screen.name
        savedStateHandle[KEY_DIFFICULTY] = s.difficulty.name
        savedStateHandle[KEY_MOVES] = s.moves
        savedStateHandle[KEY_ELAPSED] = s.elapsedSeconds
        savedStateHandle[KEY_WON] = s.isWon
        savedStateHandle[KEY_STARS] = s.starsEarned
        savedStateHandle[KEY_RECORD] = s.isNewRecord
        savedStateHandle[KEY_PLAYER_COUNT] = s.playerCount
        savedStateHandle[KEY_CURRENT_PLAYER] = s.currentPlayer
        savedStateHandle[KEY_SCORES] = s.playerScores.toIntArray()
        savedStateHandle[KEY_STREAK] = s.streak
        // Karten liegen in id-Reihenfolge (ids werden beim Mischen als Index vergeben).
        savedStateHandle[KEY_MONSTERS] = IntArray(s.cards.size) { s.cards[it].monsterId }
        savedStateHandle[KEY_MATCHED] = BooleanArray(s.cards.size) { s.cards[it].isMatched }
    }

    /**
     * Stellt nach Prozess-Tod eine Partie wieder her. Laufende Animations-Jobs
     * gibt es nicht mehr; offene, nicht gematchte Karten werden zugedreht und
     * eine laufende Partie startet pausiert, damit das Kind sich orientieren kann.
     */
    private fun restoreFromHandle() {
        val screenName: String = savedStateHandle[KEY_SCREEN] ?: return
        val restoredScreen = Screen.entries.firstOrNull { it.name == screenName } ?: return

        val difficultyName: String? = savedStateHandle[KEY_DIFFICULTY]
        val difficulty = Difficulty.entries.firstOrNull { it.name == difficultyName }

        val monsterIds: IntArray = savedStateHandle[KEY_MONSTERS] ?: IntArray(0)
        val matched: BooleanArray = savedStateHandle[KEY_MATCHED] ?: BooleanArray(0)

        // Ohne konsistente Partie-Daten nur die Navigation wiederherstellen
        // (Spiel-Screens fallen dann auf den Start zurück).
        if (difficulty == null || monsterIds.isEmpty() || matched.size != monsterIds.size) {
            if (restoredScreen == Screen.SETTINGS || restoredScreen == Screen.COLLECTION) {
                screen = restoredScreen
            }
            return
        }

        val won: Boolean = savedStateHandle[KEY_WON] ?: false
        val cards = monsterIds.mapIndexed { index, monsterId ->
            Card(
                id = index,
                monsterId = monsterId,
                // Nicht gematchte Karten kommen zugedreht zurück.
                isFaceUp = matched[index],
                isMatched = matched[index],
            )
        }
        val scores: IntArray = savedStateHandle[KEY_SCORES] ?: intArrayOf(0, 0)

        state = GameState(
            cards = cards,
            moves = savedStateHandle[KEY_MOVES] ?: 0,
            isWon = won,
            difficulty = difficulty,
            elapsedSeconds = savedStateHandle[KEY_ELAPSED] ?: 0,
            // Laufende Partie pausiert fortsetzen.
            isPaused = restoredScreen == Screen.GAME && !won,
            starsEarned = savedStateHandle[KEY_STARS] ?: 0,
            isNewRecord = savedStateHandle[KEY_RECORD] ?: false,
            playerCount = savedStateHandle[KEY_PLAYER_COUNT] ?: 1,
            currentPlayer = savedStateHandle[KEY_CURRENT_PLAYER] ?: 0,
            playerScores = scores.toList(),
            streak = savedStateHandle[KEY_STREAK] ?: 0,
        )
        screen = restoredScreen

        if (restoredScreen == Screen.GAME && !won) {
            startTimer()
        }
    }

    private companion object {
        const val KEY_SCREEN = "screen"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_MOVES = "moves"
        const val KEY_ELAPSED = "elapsed"
        const val KEY_WON = "won"
        const val KEY_STARS = "stars"
        const val KEY_RECORD = "newRecord"
        const val KEY_PLAYER_COUNT = "playerCount"
        const val KEY_CURRENT_PLAYER = "currentPlayer"
        const val KEY_SCORES = "scores"
        const val KEY_STREAK = "streak"
        const val KEY_MONSTERS = "monsterIds"
        const val KEY_MATCHED = "matched"
    }
}
