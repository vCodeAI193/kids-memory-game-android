package com.memomonster.game.model

/**
 * Schwierigkeitsgrade mit zugehöriger Rasterform.
 *
 * @param columns Spalten des Rasters
 * @param rows Zeilen des Rasters
 */
enum class Difficulty(val columns: Int, val rows: Int) {
    EASY(4, 3),   // 12 Karten
    MEDIUM(4, 4), // 16 Karten
    HARD(5, 4);   // 20 Karten

    val cardCount: Int get() = columns * rows
    val pairCount: Int get() = cardCount / 2
}

/**
 * Kompletter, unveränderlicher Zustand einer Partie.
 */
data class GameState(
    val cards: List<Card> = emptyList(),
    val moves: Int = 0,
    val isWon: Boolean = false,
    val difficulty: Difficulty = Difficulty.EASY,
)
