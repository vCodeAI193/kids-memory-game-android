package com.memomonster.game.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.memomonster.game.model.Card
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.GameState
import com.memomonster.game.model.pickNextSearchTarget

/**
 * Kapselt die Prozess-Tod-Sicherung über den [SavedStateHandle]: [save] schreibt
 * den relevanten Zustand als Bundle-fähige Primitive, [restore] stellt ihn
 * wieder her. Transiente Felder (Wackeln, Konfetti-Zähler, neu freigeschaltete
 * Monster, Peek) werden bewusst nicht gesichert.
 */
class GameStateSaver(private val handle: SavedStateHandle) {

    /** Ergebnis einer Wiederherstellung: Zustand + Ziel-Screen. */
    data class Restored(val state: GameState, val screen: Screen)

    fun save(state: GameState, screen: Screen) {
        handle[KEY_SCREEN] = screen.name
        handle[KEY_DIFFICULTY] = state.difficulty.name
        handle[KEY_MOVES] = state.moves
        handle[KEY_ELAPSED] = state.elapsedSeconds
        handle[KEY_WON] = state.isWon
        handle[KEY_STARS] = state.starsEarned
        handle[KEY_RECORD] = state.isNewRecord
        handle[KEY_PLAYER_COUNT] = state.playerCount
        handle[KEY_CURRENT_PLAYER] = state.currentPlayer
        handle[KEY_SCORES] = state.playerScores.toIntArray()
        handle[KEY_STREAK] = state.streak
        handle[KEY_MODE] = state.mode.name
        handle[KEY_SEARCH_TARGET] = state.searchTargetId ?: -1
        handle[KEY_LUPE] = state.lupeCharges
        handle[KEY_BLITZ] = state.blitzCharges
        // Karten liegen in id-Reihenfolge (ids werden beim Mischen als Index vergeben).
        handle[KEY_MONSTERS] = IntArray(state.cards.size) { state.cards[it].monsterId }
        handle[KEY_MATCHED] = BooleanArray(state.cards.size) { state.cards[it].isMatched }
    }

    /**
     * Stellt nach Prozess-Tod wieder her. Laufende Animations-Jobs existieren
     * nicht mehr: offene, nicht gematchte Karten kommen zugedreht zurück, eine
     * laufende Partie startet pausiert. Ohne konsistente Partie-Daten wird nur
     * die Navigation wiederhergestellt (Spiel-Screens fallen auf Start zurück).
     */
    fun restore(): Restored? {
        val screenName: String = handle[KEY_SCREEN] ?: return null
        val restoredScreen = Screen.entries.firstOrNull { it.name == screenName } ?: return null

        val difficulty = Difficulty.entries.firstOrNull {
            it.name == handle.get<String>(KEY_DIFFICULTY)
        }
        val monsterIds: IntArray = handle[KEY_MONSTERS] ?: IntArray(0)
        val matched: BooleanArray = handle[KEY_MATCHED] ?: BooleanArray(0)

        if (difficulty == null || monsterIds.isEmpty() || matched.size != monsterIds.size) {
            return if (restoredScreen == Screen.SETTINGS ||
                restoredScreen == Screen.COLLECTION ||
                restoredScreen == Screen.TROPHIES ||
                restoredScreen == Screen.EDITOR
            ) {
                Restored(GameState(), restoredScreen)
            } else {
                null
            }
        }

        val won: Boolean = handle[KEY_WON] ?: false
        val cards = monsterIds.mapIndexed { index, monsterId ->
            Card(
                id = index,
                monsterId = monsterId,
                // Nicht gematchte Karten kommen zugedreht zurück.
                isFaceUp = matched[index],
                isMatched = matched[index],
            )
        }
        val scores: IntArray = handle[KEY_SCORES] ?: intArrayOf(0, 0)
        val mode = GameMode.entries.firstOrNull {
            it.name == handle.get<String>(KEY_MODE)
        } ?: GameMode.CLASSIC
        val savedTarget: Int = handle[KEY_SEARCH_TARGET] ?: -1

        val state = GameState(
            cards = cards,
            moves = handle[KEY_MOVES] ?: 0,
            isWon = won,
            difficulty = difficulty,
            elapsedSeconds = handle[KEY_ELAPSED] ?: 0,
            // Laufende Partie pausiert fortsetzen.
            isPaused = restoredScreen == Screen.GAME && !won,
            starsEarned = handle[KEY_STARS] ?: 0,
            isNewRecord = handle[KEY_RECORD] ?: false,
            playerCount = handle[KEY_PLAYER_COUNT] ?: 1,
            currentPlayer = handle[KEY_CURRENT_PLAYER] ?: 0,
            playerScores = scores.toList(),
            streak = handle[KEY_STREAK] ?: 0,
            mode = mode,
            searchTargetId = when {
                mode != GameMode.SEARCH || won -> null
                savedTarget >= 0 -> savedTarget
                else -> pickNextSearchTarget(cards)
            },
            lupeCharges = handle[KEY_LUPE] ?: 0,
            blitzCharges = handle[KEY_BLITZ] ?: 0,
        )
        return Restored(state, restoredScreen)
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
        const val KEY_MODE = "mode"
        const val KEY_SEARCH_TARGET = "searchTarget"
        const val KEY_LUPE = "lupeCharges"
        const val KEY_BLITZ = "blitzCharges"
    }
}
