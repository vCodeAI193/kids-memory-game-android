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

    /**
     * Sternebewertung (1–3) rein anhand der Züge – deterministisch und kinderfair.
     * Ein perfektes Spiel braucht [pairCount] Züge.
     * - 3 Sterne bis `pairCount * 7 / 5` Züge
     * - 2 Sterne bis `pairCount * 2` Züge
     * - sonst 1 Stern
     */
    fun starsForMoves(moves: Int): Int {
        val threeStarMax = pairCount * 7 / 5
        val twoStarMax = pairCount * 2
        return when {
            moves <= threeStarMax -> 3
            moves <= twoStarMax -> 2
            else -> 1
        }
    }
}

/**
 * Kompletter, unveränderlicher Zustand einer Partie.
 */
data class GameState(
    val cards: List<Card> = emptyList(),
    val moves: Int = 0,
    val isWon: Boolean = false,
    val difficulty: Difficulty = Difficulty.EASY,
    // Verstrichene Spielzeit in Sekunden.
    val elapsedSeconds: Int = 0,
    // Spiel pausiert (Overlay sichtbar, Timer gestoppt).
    val isPaused: Boolean = false,
    // Kurze Anfangsvorschau: alle Karten offen, Eingabe gesperrt.
    val isPreviewing: Boolean = false,
    // Beim Gewinn erreichte Sterne (1–3).
    val starsEarned: Int = 0,
    // Beim Gewinn: neuer Bestwert für diesen Schwierigkeitsgrad erzielt.
    val isNewRecord: Boolean = false,
)
