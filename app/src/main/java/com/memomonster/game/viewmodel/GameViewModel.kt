package com.memomonster.game.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memomonster.game.audio.SoundManager
import com.memomonster.game.model.Card
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Steuert eine Memory-Partie: Karten mischen, Aufdecken, Paare prüfen,
 * Züge zählen und Gewinn erkennen. Spielt zudem passende Soundeffekte ab.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val soundManager = SoundManager(application.applicationContext)

    var state by mutableStateOf(GameState())
        private set

    // Anzahl der insgesamt verfügbaren Monstermotive.
    private val totalMonsters = 10

    // ID der zuerst aufgedeckten Karte, solange auf die zweite gewartet wird.
    private var firstFlippedId: Int? = null

    // Sperrt Eingaben während der Rückdreh-Animation eines Fehlversuchs.
    private var busy = false

    private var evaluationJob: Job? = null

    /** Startet eine neue Partie im gewählten Schwierigkeitsgrad. */
    fun newGame(difficulty: Difficulty = state.difficulty) {
        evaluationJob?.cancel()
        firstFlippedId = null
        busy = false

        val pairs = difficulty.pairCount
        // Monstermotive auswählen (ohne Wiederholung), pro Motiv zwei Karten.
        val monsters = (0 until totalMonsters).shuffled().take(pairs)
        val cards = monsters
            .flatMap { monsterId -> listOf(monsterId, monsterId) }
            .shuffled()
            .mapIndexed { index, monsterId -> Card(id = index, monsterId = monsterId) }

        state = GameState(cards = cards, moves = 0, isWon = false, difficulty = difficulty)
    }

    /** Reaktion auf das Antippen einer Karte. */
    fun onCardClicked(cardId: Int) {
        if (busy) return

        val card = state.cards.firstOrNull { it.id == cardId } ?: return
        // Bereits aufgedeckte oder gefundene Karten ignorieren.
        if (card.isFaceUp || card.isMatched) return

        soundManager.playFlip()
        flip(cardId, faceUp = true)

        val first = firstFlippedId
        if (first == null) {
            // Erste Karte des Zugs.
            firstFlippedId = cardId
        } else {
            // Zweite Karte -> Zug zählen und auswerten.
            state = state.copy(moves = state.moves + 1)
            evaluatePair(first, cardId)
            firstFlippedId = null
        }
    }

    private fun evaluatePair(firstId: Int, secondId: Int) {
        val first = state.cards.first { it.id == firstId }
        val second = state.cards.first { it.id == secondId }

        if (first.monsterId == second.monsterId) {
            // Treffer: beide Karten als gefunden markieren.
            state = state.copy(
                cards = state.cards.map { c ->
                    if (c.id == firstId || c.id == secondId) c.copy(isMatched = true) else c
                }
            )
            soundManager.playMatch()
            checkWin()
        } else {
            // Kein Treffer: kurz zeigen, dann verdeckt zurückdrehen.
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
        if (state.cards.isNotEmpty() && state.cards.all { it.isMatched }) {
            state = state.copy(isWon = true)
            soundManager.playWin()
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
