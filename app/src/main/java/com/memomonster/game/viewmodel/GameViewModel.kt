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
import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.Card
import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.model.DailyTask
import com.memomonster.game.model.DeckType
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.GameSettings
import com.memomonster.game.model.GameState
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.model.buildShuffledCards
import com.memomonster.game.model.dailyProgressAfterMatch
import com.memomonster.game.model.dailyTaskFor
import com.memomonster.game.model.isDailyTaskDone
import com.memomonster.game.model.jokerChargesAfterMatch
import com.memomonster.game.model.nextAvatarId
import com.memomonster.game.model.pickFreshMonster
import com.memomonster.game.model.pickNextSearchTarget
import com.memomonster.game.model.previewMillisFor
import com.memomonster.game.model.replaceMatchedPair
import com.memomonster.game.model.shouldOfferHint
import com.memomonster.game.model.shuffleHiddenCards
import com.memomonster.game.model.wirbelChargeAfterMatch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Sichtbarer Bildschirm – in der VM gehalten, damit er Rotation übersteht. */
enum class Screen { START, GAME, WIN, SETTINGS, COLLECTION, TROPHIES, EDITOR }

/**
 * Steuert eine Memory-Partie sowie Navigation, Timer, Einstellungen, Bestwerte
 * und das Sammelalbum. Unterstützt 1–2 Spieler (Pass-and-Play), Treffer-Serien
 * und stellt eine laufende Partie nach Prozess-Tod über [SavedStateHandle]
 * pausiert wieder her.
 */
class GameViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)
    private val musicManager = MusicManager(application.applicationContext)
    private val hapticManager = HapticManager(application.applicationContext)
    private val saver = GameStateSaver(savedStateHandle)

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

    // Selbst gestaltetes Monster (null, solange keines gespeichert ist).
    var customSpec by mutableStateOf<MonsterSpec?>(null)
        private set

    // Gewählte Spieler-Monster für das Spiel zu zweit.
    var playerAvatars by mutableStateOf(DEFAULT_PLAYER_AVATARS)
        private set

    // Markiertes Lieblingsmonster (null = keines).
    var favoriteMonster by mutableStateOf<Int?>(null)
        private set

    // Wie oft jedes Monster bisher gefunden wurde.
    var findCounts by mutableStateOf<Map<Int, Int>>(emptyMap())
        private set

    // Verdiente Sticker.
    var stickers by mutableStateOf<Set<Int>>(emptySet())
        private set

    /** Heutiger Kalendertag – Grundlage für Tagesaufgabe und Spieltage-Serie. */
    private val today: Long = LocalDate.now().toEpochDay()

    /** Aufgabe des Tages (deterministisch aus dem Datum). */
    val dailyTask: DailyTask get() = dailyTaskFor(today, totalMonsters)

    // Fortschritt der heutigen Tagesaufgabe.
    var dailyProgress by mutableStateOf(0)
        private set

    /** Ist die Tagesaufgabe heute schon geschafft? */
    val dailyTaskDone: Boolean get() = isDailyTaskDone(dailyTask, dailyProgress)

    // Vorbelegt mit true, damit das Tutorial nicht kurz aufblitzt,
    // bevor der persistierte Wert geladen ist.
    private var tutorialSeen by mutableStateOf(true)

    /**
     * Tutorial nur im Spiel und nur, solange es noch nie geschlossen wurde.
     * Es erklärt das Paare-Finden und passt daher nur zum klassischen Modus.
     */
    val showTutorial: Boolean
        get() = screen == Screen.GAME && !tutorialSeen && state.mode == GameMode.CLASSIC

    // Anzahl der insgesamt verfügbaren Monstermotive (= Umfang des Sammelalbums).
    val totalMonsters = 16

    private var firstFlippedId: Int? = null
    private var busy = false
    private var appInForeground = true

    // Fehlversuche in Folge (für die sanfte Hilfe im Leicht-Modus).
    private var consecutiveMisses = 0

    // Gewonnene Partien in dieser Sitzung (für die Schlafenszeit-Erinnerung).
    private var sessionWins = 0

    // Beim allerersten App-Start direkt ins Spiel springen (nur einmal prüfen).
    private var autoStartChecked = false

    // Schlafenszeit-Hinweis auf dem Gewinnbildschirm anzeigen?
    var showSleepHint by mutableStateOf(false)
        private set

    private var evaluationJob: Job? = null
    private var previewJob: Job? = null
    private var timerJob: Job? = null
    private var hintJob: Job? = null

    init {
        restoreFromHandle()
        observeRepository()
    }

    /** Sammelt alle persistierten Flows in Compose-States ein. */
    private fun observeRepository() {
        viewModelScope.launch {
            repository.settingsFlow.collect { s ->
                settings = s
                soundManager.enabled = s.soundEnabled
                hapticManager.enabled = s.hapticsEnabled
                musicManager.setEnabled(s.musicEnabled)
            }
        }
        viewModelScope.launch { repository.highscoresFlow.collect { highscores = it } }
        viewModelScope.launch { repository.unlockedMonstersFlow.collect { unlockedMonsters = it } }
        viewModelScope.launch { repository.statsFlow.collect { stats = it } }
        viewModelScope.launch { repository.selectedThemeFlow.collect { selectedTheme = it } }
        viewModelScope.launch {
            repository.tutorialSeenFlow.collect { seen ->
                tutorialSeen = seen
                // Allererster App-Start: direkt ein leichtes Spiel beginnen
                // (das Tutorial-Overlay erscheint dort ohnehin). Kein Kind
                // sollte zuerst vor einem Auswahl-Bildschirm stehen.
                if (!autoStartChecked) {
                    autoStartChecked = true
                    if (!seen && screen == Screen.START && state.cards.isEmpty()) {
                        startGame(Difficulty.EASY, playerCount = 1, mode = GameMode.CLASSIC)
                    }
                }
            }
        }
        viewModelScope.launch { repository.customMonsterFlow.collect { customSpec = it } }
        viewModelScope.launch { repository.playerAvatarsFlow.collect { playerAvatars = it } }
        viewModelScope.launch { repository.favoriteMonsterFlow.collect { favoriteMonster = it } }
        viewModelScope.launch { repository.findCountsFlow.collect { findCounts = it } }
        viewModelScope.launch { repository.stickersFlow.collect { stickers = it } }
        viewModelScope.launch { repository.dailyProgressFlow(today).collect { dailyProgress = it } }
    }

    // --- Zustands-/Navigations-Helfer (persistieren in den SavedStateHandle) --

    private fun updateState(newState: GameState) {
        state = newState
        saver.save(state, screen)
    }

    private fun navigate(target: Screen) {
        screen = target
        saver.save(state, screen)
    }

    // --- Navigation ----------------------------------------------------------

    fun startGame(
        difficulty: Difficulty,
        playerCount: Int = 1,
        mode: GameMode = GameMode.CLASSIC,
        deck: DeckType = DeckType.MONSTERS,
        coop: Boolean = false,
    ) {
        newGame(difficulty, playerCount, mode, deck, coop)
        navigate(Screen.GAME)
    }

    fun playAgain() {
        newGame(state.difficulty, state.playerCount, state.mode, state.deck, state.coop)
        navigate(Screen.GAME)
    }

    fun goToStart() {
        cancelJobs()
        submitEndlessResultIfNeeded()
        navigate(Screen.START)
    }

    /** Endlos-Partien werden beim Verlassen gewertet – sie enden nie von selbst. */
    private fun submitEndlessResultIfNeeded() {
        if (state.mode != GameMode.ENDLESS) return
        val pairs = state.playerScores.sum()
        if (pairs <= 0) return
        viewModelScope.launch { repository.submitEndlessResult(pairs) }
    }

    fun openSettings() = navigate(Screen.SETTINGS)

    fun openCollection() = navigate(Screen.COLLECTION)

    fun openTrophies() = navigate(Screen.TROPHIES)

    fun openEditor() = navigate(Screen.EDITOR)

    fun saveCustomMonster(spec: MonsterSpec) {
        viewModelScope.launch {
            repository.saveCustomMonster(spec)
            navigate(Screen.COLLECTION)
        }
    }

    // --- Spielaufbau ---------------------------------------------------------

    /**
     * Startet eine neue Partie: mischen, kurz alle Karten zeigen (außer im
     * Klang-Modus, wo es nichts zu sehen gibt), dann Timer starten.
     */
    private fun newGame(
        difficulty: Difficulty,
        playerCount: Int,
        mode: GameMode,
        deck: DeckType,
        coop: Boolean,
    ) {
        cancelJobs()
        firstFlippedId = null
        busy = false
        consecutiveMisses = 0
        showSleepHint = false

        val withPreview = mode != GameMode.SOUND
        // Zahlen- und Formen-Deck gibt es nur im Klassikmodus: Im Endlos-Modus
        // würden nachrückende Paare die Symbolzuordnung aller Karten
        // verschieben, und im Klang- bzw. Suchspiel geht es um die Monster.
        val effectiveDeck = if (mode == GameMode.CLASSIC) deck else DeckType.MONSTERS
        val cards = buildShuffledCards(
            difficulty = difficulty,
            totalMonsters = totalMonsters,
            // Während der Vorschau liegen alle Karten offen.
            faceUp = withPreview,
            // Das eigene Monster passt nur ins Monster-Deck.
            customEnabled = customSpec != null && effectiveDeck == DeckType.MONSTERS,
            // Das Lieblingsmonster ist immer mit von der Partie.
            favoriteMonsterId = favoriteMonster,
        )

        updateState(
            GameState(
                cards = cards,
                difficulty = difficulty,
                isPreviewing = withPreview,
                playerCount = playerCount.coerceIn(1, 2),
                mode = mode,
                playerAvatars = playerAvatars,
                deck = effectiveDeck,
                coop = coop && playerCount == 2,
            )
        )

        viewModelScope.launch { repository.recordGameStarted(today) }

        if (withPreview) {
            // Adaptive Vorschau: Routine verkürzt, eine schwache Partie verlängert.
            val previewMillis = previewMillisFor(difficulty, stats.gamesWon, stats.lastGameStars)
            previewJob = viewModelScope.launch {
                delay(previewMillis)
                updateState(
                    state.copy(
                        cards = state.cards.map { it.copy(isFaceUp = false) },
                        isPreviewing = false,
                        searchTargetId = if (mode == GameMode.SEARCH) {
                            pickNextSearchTarget(state.cards)
                        } else {
                            null
                        },
                    )
                )
                startTimer()
            }
        } else {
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

        if (state.mode == GameMode.SEARCH) {
            onSearchGuess(card)
            return
        }

        // Jedes Monster hat seine eigene „Stimme" beim Aufdecken; das eigene
        // Monster klingt nach seiner gewählten Farbe.
        soundManager.playVoice(voiceIdFor(card.monsterId))
        flip(cardId, faceUp = true)

        val first = firstFlippedId
        if (first == null) {
            firstFlippedId = cardId
            maybeOfferHint(card)
        } else {
            updateState(state.copy(moves = state.moves + 1))
            evaluatePair(first, cardId)
            firstFlippedId = null
        }
    }

    /**
     * Sanfte Hilfe: Nach mehreren Fehlversuchen in Folge „zwinkert" die
     * Partnerkarte der gerade aufgedeckten Karte kurz – ohne sich umzudrehen.
     */
    private fun maybeOfferHint(flipped: Card) {
        if (!shouldOfferHint(consecutiveMisses, state.mode, state.difficulty, state.playerCount)) return
        val partner = state.cards.firstOrNull {
            it.monsterId == flipped.monsterId && it.id != flipped.id && !it.isMatched
        } ?: return

        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            updateState(state.copy(hintId = partner.id))
            delay(900)
            updateState(state.copy(hintId = null))
        }
    }

    private fun voiceIdFor(monsterId: Int): Int =
        if (monsterId == CUSTOM_MONSTER_ID) customSpec?.colorIndex ?: 0 else monsterId

    /**
     * Gemeinsamer Treffer-Übergang für alle Modi: beide Karten des Monsters
     * fixieren, Score des aktiven Spielers erhöhen und – wenn [countStreak] –
     * Serie, Konfetti-Feier und Joker-Vergabe (nur 1-Spieler-Klassik) anwenden.
     */
    private fun stateAfterPairFound(s: GameState, monsterId: Int, countStreak: Boolean): GameState {
        val newStreak = if (countStreak) s.streak + 1 else s.streak
        // Joker gibt es im Solo-Spiel von Klassik und Endlos.
        val jokerModes = s.mode == GameMode.CLASSIC || s.mode == GameMode.ENDLESS
        val (lupe, blitz) = if (countStreak && jokerModes && s.playerCount == 1) {
            jokerChargesAfterMatch(newStreak, s.lupeCharges, s.blitzCharges)
        } else {
            s.lupeCharges to s.blitzCharges
        }
        val wirbel = if (countStreak && jokerModes && s.playerCount == 1) {
            wirbelChargeAfterMatch(newStreak, s.wirbelCharges)
        } else {
            s.wirbelCharges
        }
        return s.copy(
            cards = s.cards.map { c ->
                if (c.monsterId == monsterId) c.copy(isFaceUp = true, isMatched = true) else c
            },
            streak = newStreak,
            playerScores = s.playerScores.toMutableList().also {
                it[s.currentPlayer] = it[s.currentPlayer] + 1
            },
            // Ab zwei Treffern in Folge gibt es einen Mini-Konfetti-Burst.
            celebrations = if (countStreak && newStreak >= 2) s.celebrations + 1 else s.celebrations,
            lupeCharges = lupe,
            blitzCharges = blitz,
            wirbelCharges = wirbel,
        )
    }

    /** Treffer-Effekte: Tonhöhe steigt mit der Serie (gedeckelt), plus Haptik. */
    private fun playMatchFeedback(streak: Int) {
        soundManager.playMatch((1f + 0.12f * (streak - 1)).coerceAtMost(1.5f))
        hapticManager.tick()
    }

    /** Suchspiel: ein Tipp pro Zug – richtig deckt das Paar auf, falsch wackelt. */
    private fun onSearchGuess(card: Card) {
        val target = state.searchTargetId ?: return
        updateState(state.copy(moves = state.moves + 1))

        if (card.monsterId == target) {
            val next = stateAfterPairFound(state, target, countStreak = true)
            updateState(next.copy(searchTargetId = pickNextSearchTarget(next.cards)))
            playMatchFeedback(next.streak)
            recordFind(target)
            checkWin()
        } else {
            busy = true
            soundManager.playFail()
            updateState(state.copy(streak = 0, shakingIds = setOf(card.id)))
            evaluationJob = viewModelScope.launch {
                delay(400)
                updateState(state.copy(shakingIds = emptySet()))
                busy = false
            }
        }
    }

    private fun evaluatePair(firstId: Int, secondId: Int) {
        // Spannungsmoment: beide Karten zoomen kurz heran, ein Wimpernschlag
        // Stille – erst dann fällt die Entscheidung.
        busy = true
        updateState(state.copy(suspenseIds = setOf(firstId, secondId)))

        evaluationJob = viewModelScope.launch {
            delay(450)
            updateState(state.copy(suspenseIds = emptySet()))

            val first = state.cards.first { it.id == firstId }
            val second = state.cards.first { it.id == secondId }

            if (first.monsterId == second.monsterId) {
                consecutiveMisses = 0
                val next = stateAfterPairFound(state, first.monsterId, countStreak = true)
                updateState(next)
                playMatchFeedback(next.streak)
                playTwinDuet(first.monsterId)
                recordFind(first.monsterId)
                if (state.mode == GameMode.ENDLESS) {
                    // Endlos: Das Paar darf kurz gefeiert werden und macht dann
                    // Platz für ein neues Monsterpaar.
                    delay(700)
                    replaceEndlessPair(first.monsterId)
                }
                busy = false
                checkWin()
            } else {
                // Fehlversuch: wackeln, sanfter Ton, Serie zurücksetzen,
                // dann zurückdrehen und ggf. Spieler wechseln.
                consecutiveMisses++
                soundManager.playFail()
                updateState(state.copy(streak = 0, shakingIds = setOf(firstId, secondId)))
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

    /**
     * Ein gefundenes Paar zählt für den Fundzähler des Monsters und – wenn es
     * das gesuchte ist – für die Tagesaufgabe.
     */
    private fun recordFind(monsterId: Int) {
        val task = dailyTask
        val nextProgress = dailyProgressAfterMatch(task, monsterId, dailyProgress)
        viewModelScope.launch {
            repository.recordMonsterFound(monsterId)
            if (nextProgress != dailyProgress) {
                repository.updateDailyProgress(
                    epochDay = today,
                    progress = nextProgress,
                    done = isDailyTaskDone(task, nextProgress),
                    stickerId = task.stickerId,
                )
            }
        }
    }

    /** Endlos-Modus: gefundenes Paar durch ein frisches Monsterpaar ersetzen. */
    private fun replaceEndlessPair(monsterId: Int) {
        val fresh = pickFreshMonster(state.cards, totalMonsters, monsterId) ?: return
        updateState(state.copy(cards = replaceMatchedPair(state.cards, monsterId, fresh)))
    }

    /** Die wiedervereinten Zwillinge „singen" ein kurzes Zwei-Ton-Duett. */
    private fun playTwinDuet(monsterId: Int) {
        viewModelScope.launch {
            delay(250)
            soundManager.playVoice(voiceIdFor(monsterId))
            delay(280)
            soundManager.playVoice(voiceIdFor(monsterId), rateShift = 0.12f)
        }
    }

    // --- Joker (nur 1-Spieler-Klassik) ----------------------------------------

    /** Lupe: alle verdeckten Karten für kurze Zeit umdrehen. */
    fun useLupe() {
        if (state.lupeCharges <= 0 || busy || state.isPreviewing || state.isPaused || state.isWon) return
        busy = true
        updateState(state.copy(lupeCharges = state.lupeCharges - 1, isPeeking = true))
        soundManager.playFlip()
        evaluationJob = viewModelScope.launch {
            delay(1500)
            updateState(state.copy(isPeeking = false))
            busy = false
        }
    }

    /** Blitz: deckt ein zufälliges, noch verdecktes Paar automatisch auf. */
    fun useBlitz() {
        if (state.blitzCharges <= 0 || busy || state.isPreviewing || state.isPaused || state.isWon) return
        // Nicht mitten in einem halben Zug (eine Karte offen) auslösen.
        if (firstFlippedId != null) return

        val remaining = state.cards.filter { !it.isMatched }.map { it.monsterId }.distinct()
        val chosen = remaining.randomOrNull() ?: return

        // Geschenktes Paar: zählt als Fund, verlängert aber keine Serie.
        val next = stateAfterPairFound(
            state.copy(blitzCharges = state.blitzCharges - 1),
            monsterId = chosen,
            countStreak = false,
        )
        updateState(next)
        soundManager.playMatch()
        hapticManager.tick()
        checkWin()
    }

    /** Wirbel: mischt alle verdeckten Karten neu durch. */
    fun useWirbel() {
        if (state.wirbelCharges <= 0) return
        if (!canShuffleNow()) return
        updateState(
            state.copy(
                wirbelCharges = state.wirbelCharges - 1,
                cards = shuffleHiddenCards(state.cards) { it.shuffled() },
            )
        )
        soundManager.playFlip()
        hapticManager.tick()
    }

    /**
     * Schütteln mischt das verdeckte Feld – einmal pro Partie, damit es ein
     * besonderer Moment bleibt und niemand aus Versehen alles durcheinander
     * bringt.
     */
    fun onShakeDetected() {
        if (state.shakeUsed) return
        if (!canShuffleNow()) return
        updateState(
            state.copy(
                shakeUsed = true,
                cards = shuffleHiddenCards(state.cards) { it.shuffled() },
            )
        )
        soundManager.playFlip()
        hapticManager.tick()
    }

    /** Mischen ist nur in einer ruhigen Spielsituation erlaubt. */
    private fun canShuffleNow(): Boolean =
        screen == Screen.GAME && !busy && !state.isPreviewing && !state.isPaused &&
            !state.isWon && firstFlippedId == null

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
        // Der Endlos-Modus kennt kein Ende – er wird beim Verlassen gewertet.
        if (state.mode == GameMode.ENDLESS) return
        if (state.cards.isEmpty() || !state.cards.all { it.isMatched }) return

        timerJob?.cancel()
        val s = state
        // Das eigene Monster gehört nicht ins Sammelalbum der 16 Standard-Monster.
        val gameMonsters = s.cards.map { it.monsterId }.filter { it in 0 until totalMonsters }.toSet()
        val newly = gameMonsters - unlockedMonsters

        soundManager.playWin()

        // Schlafenszeit-Erinnerung (Opt-in): nach jeder fünften Partie der
        // Sitzung schlägt ein müdes Monster eine Pause vor.
        sessionWins++
        if (settings.sleepReminderEnabled && sessionWins % 5 == 0) {
            showSleepHint = true
        }

        viewModelScope.launch {
            repository.unlockMonsters(gameMonsters)
            if (s.playerCount == 1) {
                val stars = s.difficulty.starsForMoves(s.moves)
                // Bestwerte gelten nur für den klassischen Modus (vergleichbare Züge).
                val isRecord = if (s.mode == GameMode.CLASSIC) {
                    repository.submitResult(s.difficulty, s.moves, s.elapsedSeconds, stars)
                } else {
                    false
                }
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
    fun toggleSleepReminder() =
        viewModelScope.launch { repository.setSleepReminderEnabled(!settings.sleepReminderEnabled) }
    fun toggleTableMode() =
        viewModelScope.launch { repository.setTableModeEnabled(!settings.tableModeEnabled) }
    fun toggleReducedMotion() =
        viewModelScope.launch { repository.setReducedMotion(!settings.reducedMotion) }
    fun toggleHighContrast() =
        viewModelScope.launch { repository.setHighContrast(!settings.highContrast) }
    fun toggleParentLock() =
        viewModelScope.launch { repository.setParentLockEnabled(!settings.parentLockEnabled) }
    fun selectLanguage(language: String) =
        viewModelScope.launch { repository.setLanguage(language) }
    fun selectCardTheme(theme: Int) = viewModelScope.launch { repository.setCardTheme(theme) }

    /**
     * Spieler-Avatar weiterschalten: Tippen wechselt zum nächsten Monster,
     * das der andere Spieler nicht schon gewählt hat – und stellt sich vor.
     */
    fun cyclePlayerAvatar(playerIndex: Int) {
        val next = nextAvatarId(
            current = playerAvatars.getOrElse(playerIndex) { 0 },
            taken = playerAvatars.getOrElse(1 - playerIndex) { -1 },
            totalMonsters = totalMonsters,
        )
        soundManager.playVoice(next)
        viewModelScope.launch { repository.setPlayerAvatar(playerIndex, next) }
    }

    /** Schlafenszeit-Hinweis wegtippen. */
    fun dismissSleepHint() {
        showSleepHint = false
    }

    /**
     * Spielzeug-Moment: Ein angestupstes Monster (StartScreen, Album) quietscht
     * mit seiner eigenen Stimme.
     */
    fun pokeMonster(monsterId: Int) {
        soundManager.playVoice(voiceIdFor(monsterId))
    }

    /** Lieblingsmonster markieren oder abwählen (Herz im Sammelalbum). */
    fun toggleFavoriteMonster(monsterId: Int) {
        soundManager.playVoice(voiceIdFor(monsterId))
        viewModelScope.launch { repository.toggleFavoriteMonster(monsterId) }
    }

    /** Eltern-Funktion: setzt Bestwerte, Statistiken, Album und Theme zurück. */
    fun resetProgress() = viewModelScope.launch { repository.resetProgress() }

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
        hintJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelJobs()
        soundManager.release()
        musicManager.release()
    }

    // --- Prozess-Tod-Wiederherstellung (Details in GameStateSaver) ------------

    private fun restoreFromHandle() {
        val restored = saver.restore() ?: return
        state = restored.state
        screen = restored.screen
        if (restored.screen == Screen.GAME && !restored.state.isWon) {
            startTimer()
        }
    }
}
